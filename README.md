# Foodly – Native Android Food Delivery Application

**Foodly** is a polished, modern native Android food delivery application built exclusively with **Java**, **XML**, **SQLite**, **SharedPreferences**, **RecyclerView**, and **Material Design Components**, inspired by Glovo, Uber Eats, and Deliveroo.

## Tech Stack
- **Language:** Java (Java 8+)
- **UI:** XML Layouts + Material Design Components (`com.google.android.material:material:1.11.0`)
- **Database:** SQLite (`SQLiteOpenHelper` with foreign keys enabled, `DATABASE_VERSION = 2`)
- **Session Management:** `SharedPreferences` (`SessionManager`)
- **Image Performance:** Custom asynchronous `ImageLoader` with `LruCache<String, Bitmap>`, `RGB_565` downsampling (`inSampleSize`), and background `ExecutorService` thread pool.
- **Architecture:** Clean separation into `activities/`, `fragments/`, `adapters/`, `models/`, `database/`, and `utils/`

## Key Features & UI/UX Design
1. **Consistent Design System (`colors.xml`, `themes.xml`)**:
   - Brand orange (`#FF6B35`), warm neutral background (`#F8F7F4`), crisp white cards (`#FFFFFF`), 1dp warm dividers (`#EBEAE6`), and unified typography (`Foodly.Heading1`, `Foodly.SectionTitle`, `Foodly.PrimaryButton`, `Foodly.OutlinedInput`).
2. **Home Screen (`HomeFragment`)**:
   - Interactive **Location Selector** pill (updates address in SQLite & `SharedPreferences`).
   - **Search Bar** shortcut, **Promotional Banner**, **9 Food Categories** (`Burgers`, `Pizza`, `Tacos`, `Sushi`, `Pasta`, `Sandwiches`, `Salads`, `Desserts`, `Drinks`), **Recommended for You**, **Best Sellers**, and **Popular Restaurants**.
3. **Authentication (`SplashActivity`, `LoginActivity`, `RegisterActivity`)**:
   - Animated splash screen, SQLite-backed login/registration with validation and `SharedPreferences` session persistence.
4. **Restaurant Details (`RestaurantDetailsActivity`)**:
   - Hero cover image, overlapping rounded header card, rating pill, delivery time, delivery fee in MAD (`DH`), and full menu with sticky **View Basket** bar.
5. **Search (`SearchFragment`)**:
   - Real-time dynamic search across restaurant names, dish names, and categories.
6. **Basket & Checkout (`CartActivity`, `CheckoutActivity`, `OrderConfirmationActivity`)**:
   - SQLite-persisted basket with grouped quantity pill controls, automatic subtotal/delivery fee/total calculation, payment method selection, atomic order placement, and confirmation screen.
7. **Order History & Account (`OrdersFragment`, `ProfileFragment`)**:
   - Order history with status pills and profile editing/sign-out.

## How to Open and Run
1. Open **Android Studio** (Giraffe / Hedgehog / Iguana or newer).
2. Select **File > Open** and choose the `Foodly` project folder.
3. Wait for **Gradle Sync** to finish.
4. Run on an Android Emulator or physical device (API 24+).
   *(Note: If you previously installed v1 of the app, `DatabaseHelper` v2 automatically recreates and seeds the expanded 9-category / 8-restaurant / 27-dish dataset.)*
