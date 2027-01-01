from django.db import migrations
from django.db.models import Max


def remove_duplicates(apps, schema_editor):
    Favorite = apps.get_model('user_account', 'Favorite')
    Favorite.objects.filter(is_favorite=False).delete()
    keep = Favorite.objects.values('user', 'product').annotate(last=Max('id')).values_list('last', flat=True)
    Favorite.objects.exclude(pk__in=list(keep)).delete()


class Migration(migrations.Migration):

    dependencies = [
        ('user_account', '0010_auto_20210530_0243'),
    ]

    operations = [
        migrations.RunPython(remove_duplicates, migrations.RunPython.noop),
    ]
