from django.urls import path

from .views import (
    CategoryDetail, CategoryList, CheaperProduct, CommentProduct, ComparisonProduct, DetailProduct, PriceProduct,
    ProductList, PropertyProduct, RatingProduct, SearchProduct, SliderList,
)

app_name = 'home'

urlpatterns = [
    path('', SliderList.as_view(), name='home'),
    path('category/', CategoryList.as_view(), name='category'),
    path('categorydetail/<int:pk>/', CategoryDetail.as_view(), name='category_detail'),
    path('product/', ProductList.as_view(), name='amazing'),
    path('cheaper/', CheaperProduct.as_view(), name='cheaper'),
    path('product/<int:pk>/', DetailProduct.as_view(), name='product'),
    path('product/<int:pk>/comments/', CommentProduct.as_view(), name='comments'),
    path('search/', SearchProduct.as_view(), name='search'),
    path('property/<int:pk>/', PropertyProduct.as_view(), name='property'),
    path('rating/<int:pk>/', RatingProduct.as_view(), name='rating'),
    path('price/', PriceProduct.as_view(), name='price'),
    path('comparison/<int:pk>/', ComparisonProduct.as_view(), name='comparison'),
]
