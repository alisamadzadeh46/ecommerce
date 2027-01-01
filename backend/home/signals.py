from django.db.models.signals import post_delete, post_save
from django.dispatch import receiver

from .models import Comment


@receiver([post_save, post_delete], sender=Comment)
def refresh_product_score(instance, raw=False, **kwargs):
    if not raw:
        instance.product.update_score()
