from rest_framework import serializers

from home.serializer import ProductSerializer

from .models import Cart, Order, OrderItem


class CartItemSerializer(serializers.ModelSerializer):
    product = ProductSerializer(read_only=True)
    total_price = serializers.IntegerField(read_only=True)

    class Meta:
        model = Cart
        fields = ['id', 'product', 'count', 'total_price']


class CartSerializer(serializers.Serializer):
    items = CartItemSerializer(many=True)
    count = serializers.IntegerField(help_text='Number of goods')
    price = serializers.IntegerField(help_text='Total before discount')
    discount = serializers.IntegerField()
    total_price = serializers.IntegerField(help_text='Amount to pay')


class CountSerializer(serializers.Serializer):
    count = serializers.IntegerField(min_value=1, max_value=1000, default=1)


class CheckoutSerializer(serializers.Serializer):
    address = serializers.IntegerField(help_text='Id of one of your addresses')


class OrderItemSerializer(serializers.ModelSerializer):
    total_price = serializers.IntegerField(read_only=True)
    image = serializers.ImageField(source='product.image', read_only=True, default=None)

    class Meta:
        model = OrderItem
        fields = ['id', 'product', 'title', 'image', 'price', 'count', 'total_price']


class OrderSerializer(serializers.ModelSerializer):
    items = OrderItemSerializer(many=True, read_only=True)

    class Meta:
        model = Order
        fields = ['id', 'status', 'full_name', 'phone', 'city', 'street', 'postal_code', 'total_price',
                  'create_at', 'items']
