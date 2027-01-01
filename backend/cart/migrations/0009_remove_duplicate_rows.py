from django.db import migrations
from django.db.models import Max


def remove_duplicates(apps, schema_editor):
    Cart = apps.get_model('cart', 'Cart')
    Cart.objects.filter(count__lt=1).delete()
    Cart.objects.filter(pay=True).delete()
    keep = Cart.objects.values('user', 'product').annotate(last=Max('id')).values_list('last', flat=True)
    Cart.objects.exclude(pk__in=list(keep)).delete()


class Migration(migrations.Migration):

    dependencies = [
        ('cart', '0008_cart_price'),
    ]

    operations = [
        migrations.RunPython(remove_duplicates, migrations.RunPython.noop),
    ]
