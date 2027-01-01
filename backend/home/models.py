from datetime import timedelta

from django.conf import settings
from django.core.validators import MaxValueValidator, MinValueValidator
from django.db import models
from django.db.models import Avg
from django.utils import timezone
from django.utils.html import format_html
from mptt.models import MPTTModel, TreeForeignKey

STATUS = (
    ('True', 'True'),
    ('False', 'False'),
)

# The app compares the price of a product with its prices of the last six months
PRICE_PERIOD = timedelta(days=183)


def thumbnail(image):
    return format_html('<img src="{}" height="50"/>', image.url) if image else '-'


class Category(MPTTModel):
    parent = TreeForeignKey('self', blank=True, null=True, related_name='children', on_delete=models.CASCADE)
    title = models.CharField(max_length=200, verbose_name='title')
    image = models.ImageField(verbose_name='image', upload_to='category')
    slug = models.SlugField(unique=True)
    status = models.CharField(max_length=10, choices=STATUS, default='True')
    create_at = models.DateTimeField(auto_now_add=True)
    update_at = models.DateTimeField(auto_now=True)

    class Meta:
        verbose_name = 'Category'
        verbose_name_plural = 'Categories'

    class MPTTMeta:
        order_insertion_by = ['title']

    def __str__(self):
        return ' / '.join(self.get_ancestors(include_self=True).values_list('title', flat=True)) or self.title


class ProductQuerySet(models.QuerySet):
    def available(self):
        """Products that shoppers may see."""
        return self.filter(status='True', category__status='True').select_related('category')

    def search(self, text):
        query = models.Q()
        for word in text.split():
            query &= (models.Q(title__icontains=word) | models.Q(keywords__icontains=word)
                      | models.Q(description__icontains=word))
        return self.filter(query)

    def with_prices(self):
        """Reads the price history of all products at once."""
        return self.prefetch_related('children')

    def cheaper(self):
        """Products in stock whose last price change was a drop, with the biggest drop first."""
        start = timezone.localdate() - PRICE_PERIOD
        changed = self.filter(amount__gt=0, children__create_at__gte=start).distinct().with_prices()
        return sorted(
            (product for product in changed if product.got_cheaper),
            key=lambda product: product.final_price / product.highest_price,
        )


class Product(models.Model):
    category = models.ForeignKey(Category, on_delete=models.CASCADE, verbose_name='category')
    title = models.CharField(max_length=255, verbose_name='title')
    keywords = models.CharField(max_length=255, verbose_name='keywords')
    description = models.CharField(max_length=255, verbose_name='description')
    image = models.ImageField(upload_to='product_main')
    price = models.PositiveIntegerField(verbose_name='price', help_text='Regular price in dollars')
    offer = models.PositiveIntegerField(
        verbose_name='offer', default=0, blank=True,
        help_text='Sale price in dollars. Leave it 0 when there is no offer',
    )
    amount = models.PositiveIntegerField(default=0, verbose_name='amount', help_text='Number in stock')
    detail = models.TextField(verbose_name='detail')
    slug = models.SlugField(unique=True, verbose_name='slug')
    status = models.CharField(max_length=10, choices=STATUS, default='True', verbose_name='status')
    color = models.CharField(max_length=255, verbose_name='color')
    score = models.FloatField(default=0, editable=False, help_text='Average score of the approved comments')
    club = models.CharField(max_length=255, verbose_name='club')
    warranty = models.CharField(max_length=255, verbose_name='warranty')
    amazing = models.BooleanField(default=False, help_text='Show on the first page of the app')
    create_at = models.DateTimeField(auto_now_add=True)
    update_at = models.DateTimeField(auto_now=True)

    objects = ProductQuerySet.as_manager()

    class Meta:
        ordering = ['-create_at', '-id']

    def __str__(self):
        return self.title

    @property
    def final_price(self):
        return self.offer if 0 < self.offer < self.price else self.price

    @property
    def discount(self):
        """Discount in percent."""
        return round((self.price - self.final_price) * 100 / self.price) if self.price else 0

    @property
    def recent_prices(self):
        """Prices of the last six months, from the oldest to the newest."""
        start = timezone.localdate() - PRICE_PERIOD
        history = list(self.children.all())
        before = [point.price for point in history if point.create_at < start]
        # The period begins with the price that was valid on its first day
        return before[-1:] + [point.price for point in history if point.create_at >= start]

    @property
    def highest_price(self):
        """Highest price of the last six months."""
        return max([*self.recent_prices, self.final_price])

    @property
    def is_lowest_price(self):
        """True when the product was never cheaper in the last six months, and was more expensive once."""
        return self.final_price <= min([*self.recent_prices, self.final_price]) < self.highest_price

    @property
    def got_cheaper(self):
        prices = self.recent_prices
        return len(prices) > 1 and prices[-1] < prices[-2]

    def save(self, *args, **kwargs):
        super().save(*args, **kwargs)
        # Every price change becomes a point on the price chart
        last = self.children.order_by('-id').first()
        if last is None or last.price != self.final_price:
            self.children.create(title=self.title[:50], price=self.final_price)

    def update_score(self):
        average = self.comments.filter(approved=True).aggregate(value=Avg('score'))['value']
        self.score = round(average or 0, 1)
        Product.objects.filter(pk=self.pk).update(score=self.score)


class SliderQuerySet(models.QuerySet):
    def available(self):
        """Banners without a product, and banners of products that shoppers may see."""
        return self.filter(models.Q(product=None) | models.Q(product__in=Product.objects.available()))


class Slider(models.Model):
    """A banner on the first page of the app."""
    name = models.CharField(max_length=200, verbose_name='name')
    description = models.CharField(max_length=200, blank=True, default='', verbose_name='description')
    image = models.ImageField(
        verbose_name='image', upload_to='slider_main', help_text='A photo with a white background looks best',
    )
    product = models.ForeignKey(
        Product, null=True, blank=True, on_delete=models.CASCADE, verbose_name='product',
        help_text='The banner shows the price of this product and opens its page',
    )

    objects = SliderQuerySet.as_manager()

    class Meta:
        ordering = ['id']

    def __str__(self):
        return self.name


class Images(models.Model):
    product = models.ForeignKey(Product, on_delete=models.CASCADE, verbose_name='product')
    title = models.CharField(max_length=50, blank=True, verbose_name='title')
    image = models.ImageField(upload_to='product_image', verbose_name='image')

    class Meta:
        verbose_name = 'Image'
        verbose_name_plural = 'Images'
        ordering = ['id']

    def __str__(self):
        return self.title or str(self.product)


class Property(models.Model):
    product = models.ForeignKey(Product, on_delete=models.CASCADE, verbose_name='product')
    title = models.CharField(max_length=50, verbose_name='title')
    value = models.CharField(
        max_length=255, blank=True, verbose_name='value',
        help_text='A row without a value is shown as the heading of the rows after it',
    )

    class Meta:
        verbose_name_plural = 'Properties'
        ordering = ['id']

    def __str__(self):
        return self.title


class Rating(models.Model):
    product = models.ForeignKey(Product, on_delete=models.CASCADE, verbose_name='product')
    title = models.CharField(max_length=50, verbose_name='title')
    value = models.FloatField(verbose_name='value', validators=[MinValueValidator(0), MaxValueValidator(5)])

    class Meta:
        ordering = ['id']

    def __str__(self):
        return self.title


class Price(models.Model):
    product = models.ForeignKey(Product, on_delete=models.CASCADE, related_name='children', verbose_name='product')
    title = models.CharField(max_length=50, verbose_name='title')
    price = models.PositiveIntegerField(verbose_name='price')
    create_at = models.DateField(auto_now_add=True)
    update_at = models.DateField(auto_now=True)

    class Meta:
        ordering = ['create_at', 'id']

    def __str__(self):
        return self.title


class Comment(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name='comments')
    product = models.ForeignKey(Product, on_delete=models.CASCADE, related_name='comments')
    text = models.TextField(max_length=1000)
    score = models.PositiveSmallIntegerField(validators=[MinValueValidator(1), MaxValueValidator(5)])
    approved = models.BooleanField(default=False, help_text='Only approved comments are shown in the app')
    create_at = models.DateTimeField(auto_now_add=True)
    update_at = models.DateTimeField(auto_now=True)

    class Meta:
        ordering = ['-update_at', '-id']
        constraints = [models.UniqueConstraint(fields=['user', 'product'], name='one_comment_per_product')]

    def __str__(self):
        return f'{self.user} - {self.product}'
