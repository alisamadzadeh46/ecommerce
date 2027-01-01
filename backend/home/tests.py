import tempfile
from datetime import timedelta
from io import StringIO

from django.contrib.auth import get_user_model
from django.core.files.uploadedfile import SimpleUploadedFile
from django.core.management import call_command
from django.test import TestCase, override_settings
from django.utils import timezone
from rest_framework.test import APITestCase

from .models import Category, Comment, Price, Product, Slider

GIF = (b'GIF89a\x01\x00\x01\x00\x80\x00\x00\x00\x00\x00\xff\xff\xff!\xf9\x04\x01\x00\x00\x00\x00,\x00\x00\x00'
       b'\x00\x01\x00\x01\x00\x00\x02\x02D\x01\x00;')


def make_category(title='Phones', **kwargs):
    return Category.objects.create(title=title, slug=title.lower(), image='category/x.png', **kwargs)


def make_product(category, title='A71', **kwargs):
    values = dict(
        keywords='samsung', description='A phone', image='product_main/x.jpg', price=400, offer=300, amount=5,
        detail='<p>Fast &amp; light</p>', slug=title.lower().replace(' ', '-'), color='Black', club='10 points',
        warranty='18 months',
    )
    return Product.objects.create(category=category, title=title, **{**values, **kwargs})


def make_history(product, *changes):
    """Changes are (days ago, price), from the oldest to the newest."""
    product.children.all().delete()
    for days, price in changes:
        point = product.children.create(title=product.title, price=price)
        Price.objects.filter(pk=point.pk).update(create_at=timezone.localdate() - timedelta(days=days))


class ProductModelTest(TestCase):
    def setUp(self):
        self.category = make_category()

    def test_final_price_and_discount(self):
        self.assertEqual((make_product(self.category).final_price, Product.objects.get().discount), (300, 25))
        self.assertEqual(make_product(self.category, 'no offer', offer=0).final_price, 400)
        wrong = make_product(self.category, 'offer above price', offer=900)
        self.assertEqual((wrong.final_price, wrong.discount), (400, 0))

    def test_price_history_keeps_only_changes(self):
        product = make_product(self.category)
        product.save()
        product.offer = 250
        product.save()
        self.assertEqual(list(product.children.values_list('price', flat=True)), [300, 250])

    def test_price_is_compared_with_the_last_six_months(self):
        product = make_product(self.category)
        self.assertEqual((product.highest_price, product.is_lowest_price, product.got_cheaper), (300, False, False))
        # 500 is too old, but 380 was still the price when the six months began
        make_history(product, (400, 500), (300, 380), (100, 320), (10, 300))
        self.assertEqual(product.recent_prices, [380, 320, 300])
        self.assertEqual((product.highest_price, product.is_lowest_price, product.got_cheaper), (380, True, True))
        make_history(product, (100, 280), (50, 350), (10, 300))
        self.assertEqual((product.highest_price, product.is_lowest_price, product.got_cheaper), (350, False, True))
        make_history(product, (100, 280), (10, 300))
        self.assertEqual((product.highest_price, product.is_lowest_price, product.got_cheaper), (300, False, False))

    def test_score_follows_approved_comments(self):
        product = make_product(self.category)
        users = [get_user_model().objects.create_user(name) for name in ('a', 'b', 'c')]
        comments = [Comment.objects.create(user=user, product=product, text='x', score=score, approved=approved)
                    for user, score, approved in zip(users, (5, 4, 1), (True, True, False))]
        product.refresh_from_db()
        self.assertEqual(product.score, 4.5)
        comments[0].delete()
        product.refresh_from_db()
        self.assertEqual(product.score, 4)


class CatalogApiTest(APITestCase):
    def setUp(self):
        self.root = make_category('Digital')
        self.category = make_category('Phones', parent=self.root)
        self.product = make_product(self.category, amazing=True)
        self.hidden = make_product(self.category, 'Hidden', amazing=True, status='False')

    def titles(self, url):
        response = self.client.get(url)
        self.assertEqual(response.status_code, 200, url)
        return [item['title'] for item in response.data]

    def test_lists_hide_inactive_products(self):
        for url in ('/home/product/', f'/home/categorydetail/{self.category.pk}/',
                    f'/home/comparison/{self.category.pk}/', '/home/search/?q=samsung'):
            self.assertEqual(self.titles(url), ['A71'], url)

    def test_products_of_inactive_category_are_hidden(self):
        Category.objects.filter(pk=self.category.pk).update(status='False')
        self.assertEqual(self.titles('/home/product/'), [])
        self.assertEqual(self.client.get(f'/home/product/{self.product.pk}/').status_code, 404)
        self.assertEqual(self.client.get(f'/home/categorydetail/{self.category.pk}/').status_code, 404)

    def test_parent_category_contains_products_of_children(self):
        self.assertEqual(self.titles(f'/home/categorydetail/{self.root.pk}/'), ['A71'])

    def test_cheaper_products(self):
        small = make_product(self.category, 'Small drop')
        sold_out = make_product(self.category, 'Sold out', amount=0)
        expensive = make_product(self.category, 'Expensive')
        for product in (self.product, self.hidden, sold_out):
            make_history(product, (60, 600), (5, 300))
        make_history(small, (60, 330), (5, 300))
        make_history(expensive, (60, 200), (5, 300))
        self.assertEqual(self.titles('/home/cheaper/'), ['A71', 'Small drop'])
        data = self.client.get('/home/cheaper/').data[0]
        self.assertEqual((data['final_price'], data['highest_price'], data['is_lowest_price']), (300, 600, True))

    def test_price_history_is_read_once(self):
        with self.assertNumQueries(2):
            self.client.get('/home/product/')
        for number in range(3):
            make_product(self.category, f'Phone {number}', amazing=True)
        with self.assertNumQueries(2):
            self.client.get('/home/product/')

    def test_banners(self):
        Slider.objects.create(name='Sale', image='slider_main/x.jpg')
        Slider.objects.create(name='New phone', description='64 MP', image='slider_main/x.jpg', product=self.product)
        Slider.objects.create(name='Hidden', image='slider_main/x.jpg', product=self.hidden)
        sale, phone = self.client.get('/home/').data
        self.assertEqual((sale['name'], sale['product']), ('Sale', None))
        self.assertEqual((phone['description'], phone['product']['final_price']), ('64 MP', 300))

    def test_search_needs_every_word(self):
        self.assertEqual(self.titles('/home/search/?q=a71 samsung'), ['A71'])
        self.assertEqual(self.titles('/home/search/?q=a71 nokia'), [])
        self.assertEqual(self.titles('/home/search/'), [])

    def test_detail(self):
        data = self.client.get(f'/home/product/{self.product.pk}/').data
        product = data['Product'][0]
        self.assertEqual(product['detail'], 'Fast & light')
        self.assertEqual((product['final_price'], product['discount'], product['is_favorite']), (300, 25, False))
        self.assertTrue(product['image'].startswith('http://testserver/media/'))
        self.assertEqual(self.client.get('/home/product/999/').status_code, 404)
        self.assertEqual(self.client.get(f'/home/product/{self.hidden.pk}/').status_code, 404)

    def test_price_history(self):
        self.assertEqual(self.client.get(f'/home/price/?id={self.product.pk}').data[0]['price'], 300)
        self.assertEqual(self.client.get('/home/price/?id=abc').status_code, 400)

    def test_comment_waits_for_approval(self):
        url = f'/home/product/{self.product.pk}/comments/'
        self.assertEqual(self.client.post(url, {'text': 'Good', 'score': 5}).status_code, 401)
        self.client.force_authenticate(get_user_model().objects.create_user('ali'))
        self.assertEqual(self.client.post(url, {'text': 'Good', 'score': 6}).status_code, 400)
        self.assertEqual(self.client.post(url, {'text': 'Good', 'score': 5, 'approved': True}).status_code, 201)
        self.assertEqual(self.client.get(url).data, [])
        Comment.objects.get().save()
        Comment.objects.update(approved=True)
        self.assertEqual(self.client.get(url).data[0]['username'], 'ali')
        # Editing sends the comment back for approval
        self.assertEqual(self.client.post(url, {'text': 'Bad', 'score': 1}).status_code, 200)
        self.assertEqual(self.client.get(url).data, [])
        self.assertEqual(Comment.objects.count(), 1)


class DemoDataTest(APITestCase):
    def check(self, category, review):
        products = self.client.get('/home/product/').data
        self.assertEqual(len(products), 4)
        for product in products:
            history = self.client.get(f'/home/price/?id={product["id"]}').data
            self.assertEqual(history[-1]['price'], product['final_price'])
        self.assertEqual([slider['product']['is_lowest_price'] for slider in self.client.get('/home/').data], [True] * 3)
        self.assertEqual(len(self.client.get('/home/cheaper/').data), 3)
        categories = self.client.get('/home/category/').data
        self.assertEqual((len(categories), categories[0]['title']), (9, category))
        self.assertEqual(len(self.titles_of_phones()), 2)
        self.assertEqual(self.client.get('/home/product/1/comments/').data[0]['username'], review)
        self.assertEqual(self.client.get('/home/product/1/').data['Product'][0]['score'], 4.5)

    def titles_of_phones(self):
        return [product['title'] for product in self.client.get('/home/categorydetail/8/').data]

    def test_both_languages(self):
        call_command('load_demo', stdout=StringIO())
        self.check('Digital', 'Sara')
        # The other language replaces the same records
        call_command('load_demo', language='fa', stdout=StringIO())
        self.check('دیجیتال', 'سارا')
        self.assertEqual(Product.objects.count(), 4)

    def test_price_changes_stay_recent(self):
        call_command('load_demo', stdout=StringIO())
        newest = Price.objects.order_by('-create_at')[0]
        self.assertEqual(timezone.localdate() - newest.create_at, timedelta(days=31))

    def test_fixture(self):
        call_command('loaddata', 'demo', verbosity=0)
        self.assertEqual(Product.objects.count(), 4)


@override_settings(STORAGES={
    'default': {'BACKEND': 'django.core.files.storage.FileSystemStorage', 'OPTIONS': {'location': tempfile.mkdtemp()}},
    'staticfiles': {'BACKEND': 'django.contrib.staticfiles.storage.StaticFilesStorage'},
})
class AdminTest(TestCase):
    fixtures = ['demo.json']

    def setUp(self):
        self.admin = get_user_model().objects.create_superuser('admin')
        self.client.force_login(self.admin)

    def test_every_page_opens(self):
        from django.contrib import admin

        from account.models import Address, Favorite
        from cart.models import Cart, Order

        product = Product.objects.first()
        Comment.objects.create(user=self.admin, product=product, text='x', score=5)
        Favorite.objects.create(user=self.admin, product=product)
        address = Address.objects.create(user=self.admin, full_name='A', phone='1', city='C', street='S', postal_code='1')
        Cart.objects.create(user=self.admin, product=Product.objects.filter(amount__gt=0).first(), count=1)
        Order.from_cart(self.admin, address)
        Cart.objects.create(user=self.admin, product=product, count=1)
        for model in admin.site._registry:
            if model._meta.app_label not in ('home', 'user_account', 'cart'):
                continue
            base = f'/admin/{model._meta.app_label}/{model._meta.model_name}/'
            add_code = 403 if model is Order else 200
            self.assertEqual(self.client.get(base).status_code, 200, base)
            self.assertEqual(self.client.get(base + 'add/').status_code, add_code, base)
            self.assertEqual(self.client.get(f'{base}{model.objects.first().pk}/change/').status_code, 200, base)

    def test_add_slider(self):
        image = SimpleUploadedFile('x.gif', GIF, content_type='image/gif')
        response = self.client.post('/admin/home/slider/add/', {'name': 'New', 'image': image})
        self.assertEqual(response.status_code, 302)


class DocsTest(TestCase):
    def test_docs_open(self):
        for url in ('/', '/redoc/', '/schema/'):
            self.assertEqual(self.client.get(url).status_code, 200, url)
