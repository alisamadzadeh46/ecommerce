[English](README.md)

<div dir="rtl">

# فروشگاه اینترنتی

یک فروشگاه اینترنتی کامل: اپلیکیشن اندروید با کاتلین و Jetpack Compose، و بک‌اند آن با Django REST framework.

| خانه | محصول | سبد خرید | سفارش |
| --- | --- | --- | --- |
| ![خانه](docs/screenshots/home.jpg) | ![محصول](docs/screenshots/product.jpg) | ![سبد خرید](docs/screenshots/cart.jpg) | ![سفارش](docs/screenshots/order.jpg) |

| نمودار قیمت | مقایسه | حالت تیره | فارسی |
| --- | --- | --- | --- |
| ![نمودار قیمت](docs/screenshots/price-chart.jpg) | ![مقایسه](docs/screenshots/compare.jpg) | ![حالت تیره](docs/screenshots/dark.jpg) | ![فارسی](docs/screenshots/persian.jpg) |

## امکانات

**اپلیکیشن**

- صفحه‌ی خانه با اسلایدر، دسته‌بندی‌ها، پیشنهادها و محصولات محبوب
- جستجو، زیردسته‌ها و مرتب‌سازی
- صفحه‌ی محصول با عکس‌ها، مشخصات فنی، امتیازها، دیدگاه‌ها و اشتراک‌گذاری
- نمودار قیمت و مقایسه‌ی دو محصول کنار هم
- سبد خرید، آدرس‌ها، ثبت سفارش، و لغو سفارش تا پیش از ارسال
- حساب کاربری با پروفایل، رمز عبور، علاقه‌مندی‌ها و دیدگاه‌ها
- فارسی و انگلیسی، حالت روشن و تیره، گوشی و تبلت

**بک‌اند**

- API با ورود JWT و مستندات Swagger
- موجودی انبار همراه با ثبت سفارش و در یک تراکنش بررسی و کم می‌شود
- دیدگاه‌ها بعد از تأیید نمایش داده می‌شوند و امتیاز محصول از آن‌ها به دست می‌آید
- هر تغییر قیمت برای نمودار ذخیره می‌شود
- پنل مدیریت محصولات، درخت دسته‌بندی، دیدگاه‌ها و سفارش‌ها

پرداخت هنگام تحویل است و پرداخت آنلاین وجود ندارد.

## فناوری‌ها

| بخش | ساخته‌شده با |
| --- | --- |
| [android](android) | Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Coroutines, Navigation Compose, Koin, Retrofit, kotlinx.serialization, DataStore, Coil |
| [backend](backend) | Python, Django 6.1, Django REST framework, Simple JWT, dj-rest-auth, django-mptt, drf-spectacular |

اپلیکیشن دو لایه دارد. لایه‌ی `data` مدل‌ها، API و ریپازیتوری‌ها را دارد. لایه‌ی `ui` برای هر بخش اپ یک پکیج دارد و هر صفحه یک ViewModel دارد که وضعیت صفحه را با `StateFlow` می‌دهد.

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
python manage.py loaddata demo
python manage.py createsuperuser
python manage.py runserver
```

<div dir="rtl">

دستور `loaddata demo` محصولات نمونه اضافه می‌کند و اختیاری است. مستندات API در آدرس http://127.0.0.1:8000 و پنل مدیریت در آدرس http://127.0.0.1:8000/admin است.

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
