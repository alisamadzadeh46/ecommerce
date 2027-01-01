# Ecommerce

[فارسی](README.fa.md)

An online shop: an Android app written in Kotlin with Jetpack Compose, and its backend written in Django REST framework.

| Home | Product | Price history | Compare |
| --- | --- | --- | --- |
| ![Home](docs/screenshots/en/home.jpg) | ![Product](docs/screenshots/en/product.jpg) | ![Price history](docs/screenshots/en/price-history.jpg) | ![Compare](docs/screenshots/en/compare.jpg) |

| Categories | Cart | Order | Account |
| --- | --- | --- | --- |
| ![Categories](docs/screenshots/en/categories.jpg) | ![Cart](docs/screenshots/en/cart.jpg) | ![Order](docs/screenshots/en/order.jpg) | ![Account](docs/screenshots/en/account.jpg) |

Three color themes, each with a light and a dark version:

![Navy and yellow, blue, and plum and pink themes](docs/screenshots/colors.jpg)

On a tablet:

![Home page on a tablet](docs/screenshots/tablet.jpg)

## Features

**App**

- Home page with sliders, categories, popular products and the ones that just got cheaper
- Search, subcategories and sorting
- Product page with photos, technical specifications, ratings, comments and sharing
- Price history of six months with the lowest, average and highest price
- Two products side by side
- Cart, addresses, checkout, and orders that can be canceled until they are sent
- Account with profile, password, favorites and comments
- Three color themes, light and dark, which the user can change in the account page
- English and Persian, with the Persian calendar and digits
- Phone and tablet, and big letters for people who need them

**Backend**

- REST API with JWT login and Swagger documentation
- Stock is checked and changed in one transaction with the order
- Comments are shown after approval, and the score of a product comes from them
- Every price change is saved for the price history
- Messages in English and Persian
- Admin for products, category tree, comments and orders

Payment is cash on delivery. There is no online payment.

## Technologies

| Part | Built with |
| --- | --- |
| [android](android) | Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow, Coroutines, Navigation Compose, Koin, Retrofit, kotlinx.serialization, DataStore, Coil |
| [backend](backend) | Python, Django 6.1, Django REST framework, Simple JWT, dj-rest-auth, django-mptt, drf-spectacular |

The app has two layers. `data` has the models, the API and the repositories. `ui` has one package for every part of the app, where each screen has a ViewModel that gives its state as a `StateFlow`.

```
android/app/src/main/java/com/example/ecommerce
├── data
│   ├── local        tokens of the signed in user, chosen theme
│   ├── model        models of the API
│   ├── remote       Retrofit service, token refresh, errors
│   └── repository
├── di               Koin module
└── ui
    ├── common       state, forms and shared components
    ├── navigation   routes and bottom bar
    ├── theme        color themes and fonts
    └── home, search, category, product, cart, order, account
```

To add a color theme, add it to `ColorTheme`, its colors to `ui/theme/ColorThemes.kt` and its name to `AppearanceScreen.kt`. A test checks that the texts of every theme are easy to read.

## Run the backend

You need Python 3.12 or newer.

```bash
git clone https://github.com/alisamadzadeh46/ecommerce.git
cd ecommerce/backend
python -m venv venv
source venv/bin/activate        # Windows: venv\Scripts\activate
pip install -r requirements.txt
cp .env.example .env            # Windows: copy .env.example .env
```

Put a new key in `SECRET_KEY` of the `.env` file. This command makes one:

```bash
python -c "import secrets; print(secrets.token_urlsafe(50))"
```

Then make the database and start the server:

```bash
python manage.py migrate
python manage.py load_demo
python manage.py createsuperuser
python manage.py runserver
```

`load_demo` adds sample products and is optional. For Persian products use `load_demo --language fa`. The API documentation is at http://127.0.0.1:8000 and the admin is at http://127.0.0.1:8000/admin

| API | Admin |
| --- | --- |
| ![API](docs/screenshots/api.jpg) | ![Admin](docs/screenshots/admin.jpg) |

## Run the app

Open the `android` folder in Android Studio and run it on an emulator with Android 8 or newer. The emulator finds the backend of your computer by itself.

For a real phone on the same network:

1. Add the address of your computer to `android/local.properties`:

   ```properties
   apiBaseUrl=http://192.168.1.10:8000/
   ```

2. Add the same address, without the port, to `ALLOWED_HOSTS` in `backend/.env`.
3. Start the server with `python manage.py runserver 0.0.0.0:8000`

Release builds only connect to `https` addresses.

## Tests

```bash
cd backend && python manage.py test
cd android && ./gradlew testDebugUnitTest
```

The tests of the app run without a phone. One of them opens the whole app with a fake server and buys a product.
