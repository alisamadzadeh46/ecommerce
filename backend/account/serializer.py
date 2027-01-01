from django.contrib.auth import get_user_model
from django.core.validators import RegexValidator
from django.utils.translation import gettext_lazy as _
from rest_framework import serializers

from home.serializer import ProductSerializer

from .models import Address, Favorite


class UserSerializer(serializers.ModelSerializer):
    class Meta:
        model = get_user_model()
        fields = ['pk', 'username', 'email', 'first_name', 'last_name']
        read_only_fields = ['username']

    def validate_email(self, email):
        others = get_user_model().objects.exclude(pk=self.instance.pk)
        if email and others.filter(email__iexact=email).exists():
            raise serializers.ValidationError(_('This email is used by another account.'))
        return email


class FavoriteSerializer(serializers.ModelSerializer):
    product = ProductSerializer(read_only=True)

    class Meta:
        model = Favorite
        fields = ['id', 'product']


class AddressSerializer(serializers.ModelSerializer):
    phone = serializers.CharField(
        max_length=20, validators=[RegexValidator(r'^\+?[0-9]{8,15}$', _('Enter a valid phone number.'))])
    postal_code = serializers.CharField(
        validators=[RegexValidator(r'^[0-9]{10}$', _('The postal code must have 10 digits.'))])

    class Meta:
        model = Address
        fields = ['id', 'full_name', 'phone', 'city', 'street', 'postal_code']
