from dj_rest_auth.jwt_auth import get_refresh_view
from dj_rest_auth.registration.views import RegisterView
from dj_rest_auth.views import LoginView, LogoutView, PasswordChangeView, UserDetailsView
from django.urls import path

from .views import AddFavorite, DetailAddress, ListAddress, ListComment, ListFavorite

app_name = 'account'

urlpatterns = [
    path('dj-rest-auth/login/', LoginView.as_view(), name='login'),
    path('dj-rest-auth/logout/', LogoutView.as_view(), name='logout'),
    path('dj-rest-auth/registration/', RegisterView.as_view(), name='register'),
    path('dj-rest-auth/token/refresh/', get_refresh_view().as_view(), name='token_refresh'),
    path('dj-rest-auth/user/', UserDetailsView.as_view(), name='user'),
    path('dj-rest-auth/password/change/', PasswordChangeView.as_view(), name='password_change'),
    path('addfavorite/<int:pk>/', AddFavorite.as_view(), name='addfavorite'),
    path('listfavorite/', ListFavorite.as_view(), name='list_favorite'),
    path('comments/', ListComment.as_view(), name='comments'),
    path('addresses/', ListAddress.as_view(), name='addresses'),
    path('addresses/<int:pk>/', DetailAddress.as_view(), name='address'),
]
