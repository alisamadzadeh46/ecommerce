from drf_spectacular.utils import OpenApiParameter, extend_schema
from rest_framework import status
from rest_framework.exceptions import ValidationError
from rest_framework.generics import ListAPIView, ListCreateAPIView, get_object_or_404
from rest_framework.permissions import IsAuthenticatedOrReadOnly
from rest_framework.response import Response
from rest_framework.views import APIView

from .models import Category, Comment, Price, Product, Property, Rating, Slider
from .serializer import (
    CategorySerializer, CommentSerializer, PriceSerializer, ProductDetailSerializer, ProductSerializer,
    PropertySerializer, RatingSerializer, SliderSerializer,
)


class SliderList(ListAPIView):
    queryset = Slider.objects.all()
    serializer_class = SliderSerializer


class CategoryList(ListAPIView):
    queryset = Category.objects.filter(status='True')
    serializer_class = CategorySerializer


class ProductList(ListAPIView):
    """Products of the first page of the app."""
    queryset = Product.objects.available().filter(amazing=True)
    serializer_class = ProductSerializer


class CategoryDetail(ListAPIView):
    """Products of a category and all of its subcategories."""
    queryset = Product.objects.none()
    serializer_class = ProductSerializer

    def get_queryset(self):
        category = get_object_or_404(Category, pk=self.kwargs['pk'], status='True')
        return Product.objects.available().filter(category__in=category.get_descendants(include_self=True))


class ComparisonProduct(CategoryDetail):
    """Products that can be compared with the products of this category."""


@extend_schema(parameters=[OpenApiParameter('q', str, description='Words to look for')])
class SearchProduct(ListAPIView):
    queryset = Product.objects.none()
    serializer_class = ProductSerializer

    def get_queryset(self):
        text = self.request.query_params.get('q', '').strip()[:100]
        return Product.objects.available().search(text)[:50] if text else Product.objects.none()


class DetailProduct(APIView):
    @extend_schema(responses=ProductDetailSerializer)
    def get(self, request, pk):
        product = get_object_or_404(Product.objects.available(), pk=pk)
        data = {'Product': [product], 'Images': product.images_set.all()}
        return Response(ProductDetailSerializer(data, context={'request': request}).data)


class PropertyProduct(ListAPIView):
    queryset = Property.objects.all()
    serializer_class = PropertySerializer

    def get_queryset(self):
        return super().get_queryset().filter(product=self.kwargs['pk'])


class RatingProduct(ListAPIView):
    queryset = Rating.objects.all()
    serializer_class = RatingSerializer

    def get_queryset(self):
        return super().get_queryset().filter(product=self.kwargs['pk'])


@extend_schema(parameters=[OpenApiParameter('id', int, description='Product id')])
class PriceProduct(ListAPIView):
    queryset = Price.objects.all()
    serializer_class = PriceSerializer

    def get_queryset(self):
        product = self.request.query_params.get('id')
        if product is None:
            return super().get_queryset()
        if not product.isdecimal():
            raise ValidationError({'id': 'A valid integer is required.'})
        return super().get_queryset().filter(product=product)


class CommentProduct(ListCreateAPIView):
    """Approved comments. A new comment is shown after it is approved in the admin panel."""
    queryset = Comment.objects.filter(approved=True).select_related('user', 'product')
    serializer_class = CommentSerializer
    permission_classes = [IsAuthenticatedOrReadOnly]

    def get_queryset(self):
        return super().get_queryset().filter(product=self.kwargs['pk'])

    def create(self, request, *args, **kwargs):
        product = get_object_or_404(Product.objects.available(), pk=self.kwargs['pk'])
        serializer = self.get_serializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        # A second comment on the same product replaces the first one
        comment, created = Comment.objects.update_or_create(
            user=request.user, product=product, defaults={**serializer.validated_data, 'approved': False},
        )
        return Response(
            self.get_serializer(comment).data,
            status=status.HTTP_201_CREATED if created else status.HTTP_200_OK,
        )
