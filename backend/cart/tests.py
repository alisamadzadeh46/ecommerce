from django.contrib.auth import get_user_model
from rest_framework.test import APITestCase

from account.models import Address
from home.models import Product
from home.tests import make_category, make_product

from .models import Cart, Order


class CartTest(APITestCase):
    def setUp(self):
        self.user = get_user_model().objects.create_user('ali')
        self.other = get_user_model().objects.create_user('sara')
        category = make_category()
        self.phone = make_product(category, 'Phone', price=400, offer=300, amount=5)
        self.case = make_product(category, 'Case', price=20, offer=0, amount=2)
        self.address = Address.objects.create(
            user=self.user, full_name='Ali', phone='09121234567', city='Tehran', street='Azadi', postal_code='12345')
        self.client.force_authenticate(self.user)

    def add(self, product, count=1):
        return self.client.post(f'/cart/add/{product.pk}/', {'count': count})

    def checkout(self):
        return self.client.post('/cart/checkout/', {'address': self.address.pk})

    def test_login_is_required(self):
        self.client.force_authenticate(None)
        self.assertEqual(self.client.get('/cart/').status_code, 401)
        self.assertEqual(self.add(self.phone).status_code, 401)
        self.assertEqual(self.checkout().status_code, 401)

    def test_totals(self):
        self.add(self.phone, 2)
        data = self.add(self.case).data
        self.assertEqual((data['count'], data['price'], data['discount'], data['total_price']), (3, 820, 200, 620))

    def test_adding_twice_adds_up(self):
        self.add(self.phone, 2)
        data = self.add(self.phone, 1).data
        self.assertEqual([item['count'] for item in data['items']], [3])

    def test_stock_and_count_limits(self):
        self.assertEqual(self.add(self.phone, 0).status_code, 400)
        self.assertEqual(self.add(self.phone, -2).status_code, 400)
        self.assertEqual(self.add(self.phone, 4).status_code, 201)
        self.assertEqual(self.add(self.phone, 2).data['detail'], 'Only 5 left in stock.')
        Product.objects.filter(pk=self.case.pk).update(amount=0)
        self.assertEqual(self.add(self.case).data['detail'], 'This product is out of stock.')

    def test_change_and_delete(self):
        pk = self.add(self.phone).data['items'][0]['id']
        self.assertEqual(self.client.patch(f'/cart/item/{pk}/', {'count': 5}).data['total_price'], 1500)
        self.assertEqual(self.client.patch(f'/cart/item/{pk}/', {'count': 6}).status_code, 400)
        self.assertEqual(self.client.delete(f'/cart/item/{pk}/').data['items'], [])

    def test_count_can_go_down_when_stock_fell(self):
        pk = self.add(self.phone, 5).data['items'][0]['id']
        Product.objects.filter(pk=self.phone.pk).update(amount=1)
        self.assertEqual(self.client.patch(f'/cart/item/{pk}/', {'count': 4}).status_code, 200)

    def test_carts_are_separate(self):
        pk = self.add(self.phone).data['items'][0]['id']
        self.client.force_authenticate(self.other)
        self.assertEqual(self.client.get('/cart/').data['items'], [])
        self.assertEqual(self.client.patch(f'/cart/item/{pk}/', {'count': 2}).status_code, 404)
        self.assertEqual(self.client.delete(f'/cart/item/{pk}/').status_code, 404)
        self.add(self.phone, 4)
        self.assertEqual(Cart.objects.get(user=self.user).count, 1)

    def test_checkout(self):
        self.add(self.phone, 2)
        self.add(self.case)
        order = self.checkout()
        self.assertEqual(order.status_code, 201, order.data)
        self.assertEqual((order.data['total_price'], order.data['status']), (620, 'pending'))
        self.phone.refresh_from_db()
        self.assertEqual(self.phone.amount, 3)
        self.assertEqual(self.client.get('/cart/').data['items'], [])
        # Later price changes do not touch the order
        self.phone.offer = 100
        self.phone.save()
        self.assertEqual(self.client.get(f'/cart/orders/{order.data["id"]}/').data['total_price'], 620)

    def test_failed_checkout_changes_nothing(self):
        self.assertEqual(self.checkout().data['detail'], 'Your cart is empty.')
        self.add(self.phone, 2)
        self.add(self.case, 2)
        Product.objects.filter(pk=self.case.pk).update(amount=1)
        self.assertEqual(self.checkout().data['detail'], 'Only 1 of Case left in stock.')
        Product.objects.filter(pk=self.case.pk).update(status='False')
        self.assertEqual(self.checkout().data['detail'], 'Case is no longer available.')
        self.phone.refresh_from_db()
        self.assertEqual((self.phone.amount, Order.objects.count(), Cart.objects.count()), (5, 0, 2))

    def test_messages_in_persian(self):
        response = self.client.post('/cart/checkout/', {'address': self.address.pk}, headers={'accept-language': 'fa-IR'})
        self.assertEqual(response.data['detail'], 'سبد خرید شما خالی است.')

    def test_address_of_another_user(self):
        self.add(self.phone)
        self.address.user = self.other
        self.address.save()
        self.assertEqual(self.checkout().status_code, 404)

    def test_cancel_refills_stock_once(self):
        self.add(self.phone, 2)
        url = f'/cart/orders/{self.checkout().data["id"]}/cancel/'
        self.client.force_authenticate(self.other)
        self.assertEqual(self.client.post(url).status_code, 404)
        self.client.force_authenticate(self.user)
        self.assertEqual(self.client.post(url).data['status'], 'canceled')
        self.assertEqual(self.client.post(url).status_code, 400)
        self.phone.refresh_from_db()
        self.assertEqual(self.phone.amount, 5)
        self.assertEqual(len(self.client.get('/cart/orders/').data), 1)
