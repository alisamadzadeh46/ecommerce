from django.apps import AppConfig


class AccountConfig(AppConfig):
    name = 'account'
    # "account" is already the label of allauth.account
    label = 'user_account'
