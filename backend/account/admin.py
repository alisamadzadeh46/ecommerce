from django.contrib import admin

from .models import Address, Favorite


@admin.register(Favorite)
class FavoriteAdmin(admin.ModelAdmin):
    list_display = ['user', 'product']
    list_select_related = ['user', 'product']
    raw_id_fields = ['user', 'product']


@admin.register(Address)
class AddressAdmin(admin.ModelAdmin):
    list_display = ['full_name', 'city', 'phone', 'user']
    search_fields = ['full_name', 'phone', 'city']
    raw_id_fields = ['user']
