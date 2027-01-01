from django.conf import settings
from django.core.validators import MinValueValidator
from django.db import models, transaction
from django.db.models import F
from django.utils.translation import gettext as _

from home.models import Product


class CartError(Exception):
    """The cart can not become an order. The message is shown to the user."""


class Cart(models.Model):
    """One product in the cart of a user. Prices are always read from the product."""
    user = models.ForeignKey(settings.AUTH_USER_MODEL, related_name='cart', on_delete=models.CASCADE)
    product = models.ForeignKey(Product, related_name='carts', on_delete=models.CASCADE)
    count = models.PositiveIntegerField(default=1, validators=[MinValueValidator(1)], verbose_name='count')

    class Meta:
        verbose_name = 'Cart'
        verbose_name_plural = 'Cart'
        ordering = ['id']
        constraints = [models.UniqueConstraint(fields=['user', 'product'], name='one_cart_row_per_product')]

    def __str__(self):
        return f'{self.user} - {self.product}'

    @property
    def total_price(self):
        return self.product.final_price * self.count


class Order(models.Model):
    class Status(models.TextChoices):
        PENDING = 'pending', 'Pending'
        SENT = 'sent', 'Sent'
        DELIVERED = 'delivered', 'Delivered'
        CANCELED = 'canceled', 'Canceled'

    user = models.ForeignKey(settings.AUTH_USER_MODEL, related_name='orders', on_delete=models.CASCADE)
    status = models.CharField(max_length=10, choices=Status.choices, default=Status.PENDING)
    # The address is copied, so editing it later does not change old orders
    full_name = models.CharField(max_length=100)
    phone = models.CharField(max_length=20)
    city = models.CharField(max_length=100)
    street = models.CharField(max_length=255)
    postal_code = models.CharField(max_length=20)
    total_price = models.PositiveIntegerField(default=0)
    create_at = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ['-id']

    def __str__(self):
        return f'Order {self.pk}'

    @classmethod
    @transaction.atomic
    def from_cart(cls, user, address):
        rows = list(Cart.objects.select_for_update().filter(user=user))
        if not rows:
            raise CartError(_('Your cart is empty.'))
        products = {
            product.pk: product for product in
            Product.objects.select_for_update().filter(pk__in=[row.product_id for row in rows]).order_by('pk')
        }
        visible = set(Product.objects.available().filter(pk__in=products).values_list('pk', flat=True))
        order = cls.objects.create(
            user=user, full_name=address.full_name, phone=address.phone, city=address.city,
            street=address.street, postal_code=address.postal_code,
        )
        for row in rows:
            product = products[row.product_id]
            if product.pk not in visible:
                raise CartError(_('%(product)s is no longer available.') % {'product': product.title})
            if product.amount < row.count:
                raise CartError(_('Only %(count)d of %(product)s left in stock.') % {
                    'count': product.amount, 'product': product.title,
                })
            Product.objects.filter(pk=product.pk).update(amount=F('amount') - row.count)
            order.items.create(product=product, title=product.title, price=product.final_price, count=row.count)
            order.total_price += product.final_price * row.count
        order.save(update_fields=['total_price'])
        Cart.objects.filter(pk__in=[row.pk for row in rows]).delete()
        return order

    @transaction.atomic
    def cancel(self):
        """Cancels a pending order and puts its products back in stock."""
        changed = Order.objects.filter(pk=self.pk, status=self.Status.PENDING).update(status=self.Status.CANCELED)
        if changed:
            for item in self.items.all():
                Product.objects.filter(pk=item.product_id).update(amount=F('amount') + item.count)
            self.status = self.Status.CANCELED
        return bool(changed)


class OrderItem(models.Model):
    order = models.ForeignKey(Order, related_name='items', on_delete=models.CASCADE)
    product = models.ForeignKey(Product, related_name='order_items', null=True, on_delete=models.SET_NULL)
    title = models.CharField(max_length=255)
    price = models.PositiveIntegerField()
    count = models.PositiveIntegerField()

    class Meta:
        ordering = ['id']

    def __str__(self):
        return f'{self.count} x {self.title}'

    @property
    def total_price(self):
        return self.price * self.count
