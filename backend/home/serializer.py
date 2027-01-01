from html import unescape

from django.utils.html import strip_tags
from rest_framework import serializers

from .models import Category, Comment, Images, Price, Product, Property, Rating, Slider


class CategorySerializer(serializers.ModelSerializer):
    class Meta:
        model = Category
        fields = ['id', 'title', 'image', 'slug', 'parent', 'level']


class ImageSerializer(serializers.ModelSerializer):
    class Meta:
        model = Images
        fields = '__all__'


class ProductSerializer(serializers.ModelSerializer):
    final_price = serializers.IntegerField(read_only=True)
    discount = serializers.IntegerField(read_only=True)
    highest_price = serializers.IntegerField(read_only=True, help_text='Highest price of the last six months')
    is_lowest_price = serializers.BooleanField(read_only=True, help_text='Lowest price of the last six months')
    detail = serializers.SerializerMethodField()
    is_favorite = serializers.SerializerMethodField()

    class Meta:
        model = Product
        fields = [
            'id', 'category', 'title', 'keywords', 'description', 'image', 'price', 'offer', 'final_price',
            'discount', 'highest_price', 'is_lowest_price', 'amount', 'detail', 'slug', 'color', 'score', 'club',
            'warranty', 'amazing', 'is_favorite', 'create_at', 'update_at',
        ]

    def get_detail(self, product) -> str:
        return unescape(strip_tags(product.detail)).strip()

    def get_is_favorite(self, product) -> bool:
        # The root serializer is shared by the whole response, so the favorites are read only once
        context = self.context
        if 'favorite_ids' not in context:
            request = context.get('request')
            user = getattr(request, 'user', None)
            context['favorite_ids'] = (
                set(user.favorite_set.values_list('product_id', flat=True))
                if user and user.is_authenticated else set()
            )
        return product.pk in context['favorite_ids']


class SliderSerializer(serializers.ModelSerializer):
    product = ProductSerializer(read_only=True, allow_null=True)

    class Meta:
        model = Slider
        fields = ['id', 'name', 'description', 'image', 'product']


class ProductDetailSerializer(serializers.Serializer):
    Product = ProductSerializer(many=True)
    Images = ImageSerializer(many=True)


class PropertySerializer(serializers.ModelSerializer):
    class Meta:
        model = Property
        fields = '__all__'


class RatingSerializer(serializers.ModelSerializer):
    class Meta:
        model = Rating
        fields = '__all__'


class PriceSerializer(serializers.ModelSerializer):
    class Meta:
        model = Price
        fields = '__all__'


class CommentSerializer(serializers.ModelSerializer):
    username = serializers.CharField(source='user.username', read_only=True)
    product_title = serializers.CharField(source='product.title', read_only=True)

    class Meta:
        model = Comment
        fields = ['id', 'product', 'product_title', 'username', 'text', 'score', 'approved', 'update_at']
        read_only_fields = ['product', 'approved']
