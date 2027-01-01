from datetime import date, timedelta
from pathlib import Path

from django.core import serializers
from django.core.management.base import BaseCommand
from django.db import transaction
from django.utils import timezone

from home.models import Comment, Price

FIXTURES = Path(__file__).resolve().parents[2] / 'fixtures'
LANGUAGES = {'en': 'demo.json', 'fa': 'demo_fa.json'}

# The dates of the sample data were written for this day
WRITTEN_ON = date(2027, 1, 1)


class Command(BaseCommand):
    help = 'Adds sample products. Their price changes are always in the last six months.'

    def add_arguments(self, parser):
        parser.add_argument('--language', choices=LANGUAGES, default='en')

    @transaction.atomic
    def handle(self, *args, language, **options):
        age = timezone.localdate() - WRITTEN_ON
        count = 0
        with open(FIXTURES / LANGUAGES[language], encoding='utf-8') as file:
            for item in serializers.deserialize('json', file):
                self.move_dates(item.object, age)
                item.save()
                count += 1
        self.stdout.write(self.style.SUCCESS(f'Added {count} sample records.'))

    @staticmethod
    def move_dates(obj, age: timedelta):
        if isinstance(obj, (Price, Comment)):
            obj.create_at += age
            obj.update_at += age
