[English](README.md)

<div dir="rtl">

# فروشگاه اینترنتی

یک فروشگاه اینترنتی کامل: اپلیکیشن اندروید با کاتلین و Jetpack Compose، و بک‌اند آن با Django REST framework.

| خانه | محصول | سابقه‌ی قیمت | مقایسه |
| --- | --- | --- | --- |
| ![خانه](docs/screenshots/fa/home.jpg) | ![محصول](docs/screenshots/fa/product.jpg) | ![سابقه‌ی قیمت](docs/screenshots/fa/price-history.jpg) | ![مقایسه](docs/screenshots/fa/compare.jpg) |

| دسته‌ها | سبد خرید | سفارش | حساب من |
| --- | --- | --- | --- |
| ![دسته‌ها](docs/screenshots/fa/categories.jpg) | ![سبد خرید](docs/screenshots/fa/cart.jpg) | ![سفارش](docs/screenshots/fa/order.jpg) | ![حساب من](docs/screenshots/fa/account.jpg) |

سه رنگ، هر کدام با حالت روشن و تیره:

![سرمه‌ای و زرد، آبی، زرشکی و صورتی](docs/screenshots/colors.jpg)

روی تبلت:

![صفحه‌ی خانه روی تبلت](docs/screenshots/tablet.jpg)

## امکانات

**اپلیکیشن**

- صفحه‌ی خانه با اسلایدر، دسته‌بندی‌ها، محصولات محبوب و محصولاتی که تازه ارزان شده‌اند
- جستجو، زیردسته‌ها و مرتب‌سازی
- صفحه‌ی محصول با عکس‌ها، مشخصات فنی، امتیازها، دیدگاه‌ها و اشتراک‌گذاری
- سابقه‌ی قیمت شش ماه گذشته با کمترین، میانگین و بیشترین قیمت
- مقایسه‌ی دو محصول کنار هم
- سبد خرید، آدرس‌ها، ثبت سفارش، و لغو سفارش تا پیش از ارسال
- حساب کاربری با پروفایل، رمز عبور، علاقه‌مندی‌ها و دیدگاه‌ها
- سه رنگ با حالت روشن و تیره که کاربر از صفحه‌ی حساب عوض می‌کند
- فارسی و انگلیسی، با تاریخ شمسی و عددهای فارسی
- گوشی و تبلت، و پشتیبانی از خط درشت

**بک‌اند**

- API با ورود JWT و مستندات Swagger
- موجودی انبار همراه با ثبت سفارش و در یک تراکنش بررسی و کم می‌شود
- دیدگاه‌ها بعد از تأیید نمایش داده می‌شوند و امتیاز محصول از آن‌ها به دست می‌آید
- هر تغییر قیمت برای سابقه‌ی قیمت ذخیره می‌شود
- پیام‌ها به فارسی و انگلیسی
- پنل مدیریت محصولات، درخت دسته‌بندی، دیدگاه‌ها و سفارش‌ها

پرداخت هنگام تحویل است و پرداخت آنلاین وجود ندارد.

## فناوری‌ها

| بخش | ساخته‌شده با |
| --- | --- |
| [android](android) | Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Coroutines, Navigation Compose, Koin, Retrofit, kotlinx.serialization, DataStore, Coil |
| [backend](backend) | Python, Django 6.1, Django REST framework, Simple JWT, dj-rest-auth, django-mptt, drf-spectacular |

اپلیکیشن دو لایه دارد. لایه‌ی `data` مدل‌ها، API و ریپازیتوری‌ها را دارد. لایه‌ی `ui` برای هر بخش اپ یک پکیج دارد و هر صفحه یک ViewModel دارد که وضعیت صفحه را با `StateFlow` می‌دهد.

برای اضافه کردن یک رنگ تازه، آن را به `ColorTheme`، رنگ‌هایش را به `ui/theme/ColorThemes.kt` و نامش را به `AppearanceScreen.kt` اضافه کنید. یک تست بررسی می‌کند که نوشته‌های همه‌ی رنگ‌ها خوانا باشند.

## اجرای بک‌اند

به پایتون ۳٫۱۲ یا جدیدتر نیاز دارید.

</div>

```bash
git clone https://github.com/alisamadzadeh46/ecommerce.git
cd ecommerce/backend
python -m venv venv
source venv/bin/activate        # Windows: venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env            # Windows: copy .env.example .env
```

<div dir="rtl">

در فایل <code dir="ltr">.env</code> برای `SECRET_KEY` یک کلید تازه بگذارید. این دستور یک کلید می‌سازد:

</div>

```bash
python -c "import secrets; print(secrets.token_urlsafe(50))"
```

<div dir="rtl">

بعد دیتابیس را بسازید و سرور را اجرا کنید:

</div>

```bash
python manage.py migrate
python manage.py load_demo --language fa
python manage.py createsuperuser
python manage.py runserver
```

<div dir="rtl">

دستور `load_demo` محصولات نمونه اضافه می‌کند و اختیاری است. بدون `--language fa` محصولات انگلیسی اضافه می‌شوند. مستندات API در آدرس http://127.0.0.1:8000 و پنل مدیریت در آدرس http://127.0.0.1:8000/admin است.

| مستندات API | پنل مدیریت |
| --- | --- |
| ![مستندات API](docs/screenshots/api.jpg) | ![پنل مدیریت](docs/screenshots/admin.jpg) |

## اجرای اپلیکیشن

پوشه‌ی `android` را در Android Studio باز کنید و روی شبیه‌ساز با اندروید ۸ یا جدیدتر اجرا کنید. شبیه‌ساز خودش بک‌اند کامپیوتر شما را پیدا می‌کند.

برای گوشی واقعی در همان شبکه، آدرس کامپیوتر خود را در فایل `android/local.properties` بنویسید:

</div>

```properties
apiBaseUrl=http://192.168.1.10:8000/
```

<div dir="rtl">

همان آدرس را بدون پورت به `ALLOWED_HOSTS` در فایل `backend/.env` اضافه کنید و سرور را این‌طور اجرا کنید:

</div>

```bash
python manage.py runserver 0.0.0.0:8000
```

<div dir="rtl">

نسخه‌ی release فقط به آدرس‌های `https` وصل می‌شود.

## تست‌ها

</div>

```bash
cd backend && python manage.py test
cd android && ./gradlew testDebugUnitTest
```

<div dir="rtl">

تست‌های اپ بدون گوشی اجرا می‌شوند. یکی از آن‌ها کل اپ را با یک سرور ساختگی باز می‌کند و یک محصول می‌خرد.

</div>
