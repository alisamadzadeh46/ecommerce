from django.utils.translation import gettext as _
from drf_spectacular.utils import extend_schema
from rest_framework import status
from rest_framework.exceptions import ValidationError
from rest_framework.generics import ListAPIView, RetrieveAPIView, get_object_or_404
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView

from account.models import Address
from home.models import Product

from .models import Cart, CartError, Order
from .serializer import CartSerializer, CheckoutSerializer, CountSerializer, OrderSerializer


class CartAPIView(APIView):
    """Every cart request answers with the whole cart, so the app never calculates prices."""
    permission_classes = [IsAuthenticated]

    def cart_response(self, code=status.HTTP_200_OK):
        items = list(Cart.objects.filter(user=self.request.user).select_related('product')
                     .prefetch_related('product__children'))
        price = sum(item.product.price * item.count for item in items)
        total = sum(item.total_price for item in items)
        data = {
            'items': items,
            'count': sum(item.count for item in items),
            'price': price,
            'discount': price - total,
            'total_price': total,
        }
        return Response(CartSerializer(data, context={'request': self.request}).data, status=code)

    def get_count(self):
        serializer = CountSerializer(data=self.request.data)
        serializer.is_valid(raise_exception=True)
        return serializer.validated_data['count']

    @staticmethod
    def check_stock(product, count):
        if product.amount == 0:
            raise ValidationError({'detail': _('This product is out of stock.')})
        if product.amount < count:
            raise ValidationError({'detail': _('Only %(count)d left in stock.') % {'count': product.amount}})


class CartDetail(CartAPIView):
    @extend_schema(responses=CartSerializer)
    def get(self, request):
        return self.cart_response()


class AddCart(CartAPIView):
    @extend_schema(request=CountSerializer, responses={201: CartSerializer})
    def post(self, request, pk):
        """Adds to the number that is already in the cart."""
        product = get_object_or_404(Product.objects.available(), pk=pk)
        count = self.get_count()
        row = Cart.objects.filter(user=request.user, product=product).first()
        self.check_stock(product, count + (row.count if row else 0))
        if row:
            row.count += count
            row.save()
        else:
            Cart.objects.create(user=request.user, product=product, count=count)
        return self.cart_response(status.HTTP_201_CREATED)


class CartItem(CartAPIView):
    @extend_schema(request=CountSerializer, responses=CartSerializer)
    def patch(self, request, pk):
        row = get_object_or_404(Cart.objects.select_related('product'), pk=pk, user=request.user)
        count = self.get_count()
        if count > row.count:
            self.check_stock(row.product, count)
        row.count = count
        row.save()
        return self.cart_response()

    @extend_schema(responses=CartSerializer)
    def delete(self, request, pk):
        get_object_or_404(Cart, pk=pk, user=request.user).delete()
        return self.cart_response()


class Checkout(APIView):
    permission_classes = [IsAuthenticated]

    @extend_schema(request=CheckoutSerializer, responses={201: OrderSerializer})
    def post(self, request):
        """Turns the cart into an order. It is paid in cash on delivery."""
        serializer = CheckoutSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        address = get_object_or_404(Address, pk=serializer.validated_data['address'], user=request.user)
        try:
            order = Order.from_cart(request.user, address)
        except CartError as error:
            raise ValidationError({'detail': str(error)})
        return Response(OrderSerializer(order, context={'request': request}).data, status=status.HTTP_201_CREATED)


class OrderMixin:
    queryset = Order.objects.prefetch_related('items__product')
    permission_classes = [IsAuthenticated]
    serializer_class = OrderSerializer

    def get_queryset(self):
        return super().get_queryset().filter(user=self.request.user)


class ListOrder(OrderMixin, ListAPIView):
    pass


class DetailOrder(OrderMixin, RetrieveAPIView):
    pass


class CancelOrder(APIView):
    permission_classes = [IsAuthenticated]

    @extend_schema(request=None, responses=OrderSerializer)
    def post(self, request, pk):
        order = get_object_or_404(Order, pk=pk, user=request.user)
        if not order.cancel():
            raise ValidationError({'detail': _('This order can no longer be canceled.')})
        return Response(OrderSerializer(order, context={'request': request}).data)
