from unittest.mock import patch

from django.contrib.auth import get_user_model
from django.core.cache import cache
from rest_framework.test import APITestCase

from home.models import Comment
from home.tests import make_category, make_product

from .models import Address, Favorite

AUTH = '/account/dj-rest-auth/'
PASSWORD = 'Str0ng-pass-word'


class TokenTest(APITestCase):
    def setUp(self):
        cache.clear()

    def register(self, **kwargs):
        data = {'username': 'ali', 'password1': PASSWORD, 'password2': PASSWORD, **kwargs}
        return self.client.post(AUTH + 'registration/', data)

    def test_register_and_use_token(self):
        response = self.register()
        self.assertEqual(response.status_code, 201, response.data)
        self.assertTrue(response.data['access'] and response.data['refresh'])
        self.client.credentials(HTTP_AUTHORIZATION='Bearer ' + response.data['access'])
        self.assertEqual(self.client.get(AUTH + 'user/').data['username'], 'ali')

    def test_register_errors(self):
        self.assertIn('password1', self.register(password1='123', password2='123').data)
        self.register()
        self.assertIn('username', self.register().data)

    def test_login_refresh_logout(self):
        self.register()
        self.assertEqual(self.client.post(AUTH + 'login/', {'username': 'ali', 'password': 'x'}).status_code, 400)
        tokens = self.client.post(AUTH + 'login/', {'username': 'ali', 'password': PASSWORD}).data
        refresh = {'refresh': tokens['refresh']}
        self.assertIn('access', self.client.post(AUTH + 'token/refresh/', refresh).data)
        self.client.credentials(HTTP_AUTHORIZATION='Bearer ' + tokens['access'])
        self.assertEqual(self.client.post(AUTH + 'logout/', refresh).status_code, 200)
        self.client.credentials()
        self.assertEqual(self.client.post(AUTH + 'token/refresh/', refresh).status_code, 401)

    def test_change_password(self):
        self.client.credentials(HTTP_AUTHORIZATION='Bearer ' + self.register().data['access'])
        new = {'new_password1': 'An0ther-pass-word', 'new_password2': 'An0ther-pass-word'}
        response = self.client.post(AUTH + 'password/change/', {'old_password': 'x', **new})
        self.assertIn('old_password', response.data)
        response = self.client.post(AUTH + 'password/change/', {'old_password': PASSWORD, **new})
        self.assertEqual(response.status_code, 200)

    # The clock stands still, so a slow computer does not change the result
    @patch('rest_framework.throttling.SimpleRateThrottle.timer', return_value=1000.0)
    def test_login_is_throttled(self, timer):
        codes = [self.client.post(AUTH + 'login/', {'username': 'x', 'password': 'x'}).status_code for _ in range(21)]
        self.assertEqual((codes[0], codes[-1]), (400, 429))


class AccountApiTest(APITestCase):
    def setUp(self):
        cache.clear()
        self.user = get_user_model().objects.create_user('ali')
        self.other = get_user_model().objects.create_user('sara')
        self.product = make_product(make_category())
        self.client.force_authenticate(self.user)

    def test_login_is_required(self):
        self.client.force_authenticate(None)
        for url in ('listfavorite/', 'comments/', 'addresses/'):
            self.assertEqual(self.client.get('/account/' + url).status_code, 401, url)
        self.assertEqual(self.client.post(f'/account/addfavorite/{self.product.pk}/').status_code, 401)

    def test_edit_profile(self):
        data = {'first_name': 'Ali', 'last_name': 'M', 'email': 'ali@example.com'}
        self.assertEqual(self.client.patch(AUTH + 'user/', data).status_code, 200)
        self.user.refresh_from_db()
        self.assertEqual((self.user.first_name, self.user.email), ('Ali', 'ali@example.com'))
        self.client.force_authenticate(self.other)
        self.assertIn('email', self.client.patch(AUTH + 'user/', {'email': 'ALI@example.com'}).data)

    def test_favorites(self):
        url = f'/account/addfavorite/{self.product.pk}/'
        self.assertEqual(self.client.post(url).status_code, 201)
        self.assertEqual(self.client.post(url).status_code, 200)
        self.assertEqual(Favorite.objects.count(), 1)
        product = self.client.get('/account/listfavorite/').data[0]['product']
        self.assertTrue(product['is_favorite'])
        # The app needs a full address to load the image
        self.assertTrue(product['image'].startswith('http://testserver/'))
        self.assertEqual(self.client.delete(url).status_code, 204)
        self.assertEqual(self.client.get('/account/listfavorite/').data, [])
        self.assertEqual(self.client.post('/account/addfavorite/999/').status_code, 404)

    def test_my_comments_contain_waiting_ones(self):
        Comment.objects.create(user=self.user, product=self.product, text='mine', score=4)
        Comment.objects.create(user=self.other, product=self.product, text='other', score=4, approved=True)
        self.assertEqual([item['text'] for item in self.client.get('/account/comments/').data], ['mine'])

    def test_addresses_are_private(self):
        data = {'full_name': 'Ali', 'phone': '09121234567', 'city': 'Tehran', 'street': 'Azadi', 'postal_code': '1234567890'}
        self.assertEqual(self.client.post('/account/addresses/', {**data, 'phone': 'abc'}).status_code, 400)
        wrong = self.client.post('/account/addresses/', {**data, 'postal_code': '1234'})
        self.assertEqual(wrong.data['postal_code'], ['The postal code must have 10 digits.'])
        pk = self.client.post('/account/addresses/', data).data['id']
        url = f'/account/addresses/{pk}/'
        self.assertEqual(self.client.patch(url, {'city': 'Karaj'}).data['city'], 'Karaj')
        self.client.force_authenticate(self.other)
        self.assertEqual(self.client.get('/account/addresses/').data, [])
        self.assertEqual(self.client.delete(url).status_code, 404)
        self.client.force_authenticate(self.user)
        self.assertEqual(self.client.delete(url).status_code, 204)
        self.assertFalse(Address.objects.exists())
