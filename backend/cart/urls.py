from django.urls import path

from .views import AddCart, CancelOrder, CartDetail, CartItem, Checkout, DetailOrder, ListOrder

app_name = 'cart'

urlpatterns = [
    path('', CartDetail.as_view(), name='cart'),
    path('add/<int:pk>/', AddCart.as_view(), name='add'),
    path('item/<int:pk>/', CartItem.as_view(), name='item'),
    path('checkout/', Checkout.as_view(), name='checkout'),
    path('orders/', ListOrder.as_view(), name='orders'),
    path('orders/<int:pk>/', DetailOrder.as_view(), name='order'),
    path('orders/<int:pk>/cancel/', CancelOrder.as_view(), name='cancel_order'),
]
