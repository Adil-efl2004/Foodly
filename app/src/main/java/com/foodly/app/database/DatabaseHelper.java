package com.foodly.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.foodly.app.models.CartItem;
import com.foodly.app.models.Category;
import com.foodly.app.models.Order;
import com.foodly.app.models.OrderItem;
import com.foodly.app.models.Product;
import com.foodly.app.models.Restaurant;
import com.foodly.app.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite database helper managing Foodly's local storage, schema, seeding, and CRUD operations.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "foodly.db";
    private static final int DATABASE_VERSION = 2;

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_RESTAURANTS = "restaurants";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_CART = "cart_items";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_ORDER_ITEMS = "order_items";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL, " +
                "address TEXT DEFAULT 'Casablanca, Morocco')");

        db.execSQL("CREATE TABLE " + TABLE_CATEGORIES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "image_key TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_RESTAURANTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "cuisine_type TEXT NOT NULL, " +
                "rating REAL NOT NULL, " +
                "delivery_time TEXT NOT NULL, " +
                "delivery_fee REAL NOT NULL, " +
                "description TEXT NOT NULL, " +
                "image_key TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "restaurant_id INTEGER NOT NULL, " +
                "category_id INTEGER NOT NULL, " +
                "name TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "price REAL NOT NULL, " +
                "image_key TEXT NOT NULL, " +
                "is_popular INTEGER DEFAULT 0, " +
                "FOREIGN KEY(restaurant_id) REFERENCES " + TABLE_RESTAURANTS + "(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(category_id) REFERENCES " + TABLE_CATEGORIES + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_CART + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "restaurant_id INTEGER NOT NULL, " +
                "product_name TEXT NOT NULL, " +
                "unit_price REAL NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "image_key TEXT NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(product_id) REFERENCES " + TABLE_PRODUCTS + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "customer_name TEXT NOT NULL, " +
                "delivery_address TEXT NOT NULL, " +
                "phone TEXT NOT NULL, " +
                "payment_method TEXT NOT NULL, " +
                "subtotal REAL NOT NULL, " +
                "delivery_fee REAL NOT NULL, " +
                "total_amount REAL NOT NULL, " +
                "status TEXT NOT NULL, " +
                "order_date TEXT NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLE_ORDER_ITEMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "product_name TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "unit_price REAL NOT NULL, " +
                "FOREIGN KEY(order_id) REFERENCES " + TABLE_ORDERS + "(id) ON DELETE CASCADE)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESTAURANTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Seeds realistic categories, restaurants, and menu items on database creation.
     */
    private void seedInitialData(SQLiteDatabase db) {
        long catBurgers = insertCategory(db, "Burgers", "burgers");
        long catPizza = insertCategory(db, "Pizza", "pizza");
        long catTacos = insertCategory(db, "Tacos", "tacos");
        long catSushi = insertCategory(db, "Sushi", "sushi");
        long catPasta = insertCategory(db, "Pasta", "pasta");
        long catSandwiches = insertCategory(db, "Sandwiches", "sandwiches");
        long catSalads = insertCategory(db, "Salads", "salads");
        long catDesserts = insertCategory(db, "Desserts", "desserts");
        long catDrinks = insertCategory(db, "Drinks", "drinks");

        long rBurger = insertRestaurant(db, "Casa Burger", "Burgers • American", 4.8, "20-30 min", 15.0,
                "Artisanal smash burgers grilled to perfection with fresh brioche buns and house sauces.", "burgers");
        long rPizza = insertRestaurant(db, "Napoli Woodfire", "Pizza • Italian", 4.7, "25-35 min", 18.0,
                "Authentic Neapolitan pizzas baked in a stone wood-fired oven with mozzarella di bufala.", "pizza");
        long rTacos = insertRestaurant(db, "Tacos de Lyon", "Tacos • Fast Food", 4.6, "15-25 min", 12.0,
                "Generous French-style tacos with crispy fries, melted cheese sauce, and marinated meats.", "tacos");
        long rSushi = insertRestaurant(db, "Tokyo Roll", "Sushi • Japanese", 4.9, "30-40 min", 20.0,
                "Fresh salmon, tuna, and signature maki rolls prepared daily by experienced sushi chefs.", "sushi");
        long rPasta = insertRestaurant(db, "Pasta & Co", "Pasta • Italian", 4.8, "20-30 min", 15.0,
                "Fresh handmade tagliatelle, truffle ravioli, and rich slow-simmered Italian sauces.", "pasta");
        long rGreen = insertRestaurant(db, "Green & Toast", "Salads • Sandwiches", 4.7, "15-25 min", 12.0,
                "Gourmet sourdough club sandwiches and vibrant farm-fresh salad bowls.", "salads");
        long rDessert = insertRestaurant(db, "Sweet Corner", "Desserts • Bakery", 4.8, "20-30 min", 10.0,
                "Handcrafted tiramisu, chocolate fondant, cheesecakes, and Belgian waffles.", "desserts");
        long rDrinks = insertRestaurant(db, "Fresh Bar", "Drinks • Smoothies", 4.6, "15-20 min", 10.0,
                "Cold-pressed juices, tropical smoothies, iced lattes, and refreshing mojitos.", "drinks");

        // Casa Burger
        insertProduct(db, rBurger, catBurgers, "Classic Smash Burger", "Double beef patty, cheddar, pickles, house sauce", 55.0, "burgers", 1);
        insertProduct(db, rBurger, catBurgers, "Truffle Mushroom Burger", "Beef patty, swiss cheese, sautéed mushrooms, truffle mayo", 72.0, "burgers", 1);
        insertProduct(db, rBurger, catBurgers, "Crispy Chicken Burger", "Buttermilk fried chicken, coleslaw, spicy mayo", 52.0, "burgers", 0);
        insertProduct(db, rBurger, catDrinks, "Vanilla Milkshake", "Creamy Madagascar vanilla bean milkshake", 32.0, "drinks", 0);

        // Napoli Woodfire
        insertProduct(db, rPizza, catPizza, "Margherita Classica", "San Marzano tomato, fresh mozzarella, basil", 65.0, "pizza", 1);
        insertProduct(db, rPizza, catPizza, "Pepperoni Diavola", "Spicy pepperoni, mozzarella, oregano, chili oil", 82.0, "pizza", 1);
        insertProduct(db, rPizza, catPizza, "Quattro Formaggi", "Mozzarella, gorgonzola, parmesan, goat cheese", 85.0, "pizza", 0);
        insertProduct(db, rPizza, catDesserts, "Tiramisu Maison", "Espresso-soaked ladyfingers with mascarpone cream", 40.0, "desserts", 0);

        // Tacos de Lyon
        insertProduct(db, rTacos, catTacos, "Tacos Poulet Curry", "Grilled curry chicken, fries, cheese sauce", 45.0, "tacos", 1);
        insertProduct(db, rTacos, catTacos, "Tacos Viande Hachée", "Seasoned minced beef, fries, cheddar sauce", 48.0, "tacos", 0);
        insertProduct(db, rTacos, catTacos, "Tacos Mixte XL", "Chicken & beef, double cheese, Algerian sauce", 60.0, "tacos", 1);
        insertProduct(db, rTacos, catDrinks, "Mojito Fraise", "Fresh strawberry, mint, lime, sparkling water", 25.0, "drinks", 0);

        // Tokyo Roll
        insertProduct(db, rSushi, catSushi, "Salmon Avocado Roll (8 pcs)", "Fresh Atlantic salmon, creamy avocado, sesame", 75.0, "sushi", 1);
        insertProduct(db, rSushi, catSushi, "Dragon Crunch Roll (8 pcs)", "Tempura shrimp, avocado, unagi glaze, crispy flakes", 95.0, "sushi", 1);
        insertProduct(db, rSushi, catSushi, "California Classic (8 pcs)", "Crab stick, cucumber, avocado, tobiko", 65.0, "sushi", 0);

        // Pasta & Co
        insertProduct(db, rPasta, catPasta, "Truffle Alfredo Tagliatelle", "Fresh egg pasta, parmesan cream, black truffle", 78.0, "pasta", 1);
        insertProduct(db, rPasta, catPasta, "Penne Arrabbiata", "Spicy San Marzano tomato sauce, garlic, basil", 58.0, "pasta", 0);
        insertProduct(db, rPasta, catPasta, "Salmon Pesto Linguine", "Grilled salmon flakes, basil pesto, pine nuts", 84.0, "pasta", 0);

        // Green & Toast
        insertProduct(db, rGreen, catSandwiches, "Avocado Chicken Club", "Toasted sourdough, grilled chicken, avocado, greens", 54.0, "sandwiches", 1);
        insertProduct(db, rGreen, catSalads, "Mediterranean Caesar Bowl", "Crisp romaine, grilled chicken, cherry tomatoes, parmesan", 58.0, "salads", 1);
        insertProduct(db, rGreen, catSandwiches, "Smoked Turkey Panini", "Melted provolone, turkey breast, pesto mayo", 49.0, "sandwiches", 0);

        // Sweet Corner
        insertProduct(db, rDessert, catDesserts, "Chocolate Fondant", "Warm dark chocolate cake with molten center & berries", 42.0, "desserts", 1);
        insertProduct(db, rDessert, catDesserts, "Lotus Biscoff Cheesecake", "Creamy cheesecake topped with Biscoff spread", 48.0, "desserts", 0);
        insertProduct(db, rDessert, catDesserts, "Belgian Waffle Nutella", "Crispy waffle with Nutella and fresh strawberries", 38.0, "desserts", 0);

        // Fresh Bar
        insertProduct(db, rDrinks, catDrinks, "Avocado Almond Smoothie", "Rich Moroccan avocado blended with almonds & honey", 30.0, "drinks", 1);
        insertProduct(db, rDrinks, catDrinks, "Fresh Orange & Ginger", "100% cold-pressed oranges with zesty ginger", 22.0, "drinks", 0);
        insertProduct(db, rDrinks, catDrinks, "Iced Caramel Macchiato", "Double espresso, cold milk, caramel drizzle", 28.0, "drinks", 0);
    }

    private long insertCategory(SQLiteDatabase db, String name, String imageKey) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("image_key", imageKey);
        return db.insert(TABLE_CATEGORIES, null, cv);
    }

    private long insertRestaurant(SQLiteDatabase db, String name, String cuisine, double rating,
                                  String deliveryTime, double deliveryFee, String desc, String imageKey) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("cuisine_type", cuisine);
        cv.put("rating", rating);
        cv.put("delivery_time", deliveryTime);
        cv.put("delivery_fee", deliveryFee);
        cv.put("description", desc);
        cv.put("image_key", imageKey);
        return db.insert(TABLE_RESTAURANTS, null, cv);
    }

    private void insertProduct(SQLiteDatabase db, long restaurantId, long categoryId, String name,
                               String desc, double price, String imageKey, int isPopular) {
        ContentValues cv = new ContentValues();
        cv.put("restaurant_id", restaurantId);
        cv.put("category_id", categoryId);
        cv.put("name", name);
        cv.put("description", desc);
        cv.put("price", price);
        cv.put("image_key", imageKey);
        cv.put("is_popular", isPopular);
        db.insert(TABLE_PRODUCTS, null, cv);
    }

    // ==================== USER AUTH & PROFILE ====================

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE email = ?", new String[]{email.trim()});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public long registerUser(String fullName, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("email", email.trim());
        cv.put("password", password);
        cv.put("address", "Casablanca, Morocco");
        return db.insert(TABLE_USERS, null, cv);
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, full_name, email, password, address FROM " + TABLE_USERS + " WHERE email = ? AND password = ?",
                new String[]{email.trim(), password}
        );
        User user = null;
        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4)
            );
        }
        cursor.close();
        return user;
    }

    public boolean updateUserProfile(int userId, String fullName, String address) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("address", address.trim());
        int rows = db.update(TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    // ==================== CATEGORIES & RESTAURANTS ====================

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, name, image_key FROM " + TABLE_CATEGORIES, null);
        while (cursor.moveToNext()) {
            list.add(new Category(cursor.getInt(0), cursor.getString(1), cursor.getString(2)));
        }
        cursor.close();
        return list;
    }

    public List<Restaurant> getAllRestaurants() {
        List<Restaurant> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, name, cuisine_type, rating, delivery_time, delivery_fee, description, image_key FROM " + TABLE_RESTAURANTS, null);
        while (cursor.moveToNext()) {
            list.add(cursorToRestaurant(cursor));
        }
        cursor.close();
        return list;
    }

    public Restaurant getRestaurantById(int restaurantId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, name, cuisine_type, rating, delivery_time, delivery_fee, description, image_key FROM " + TABLE_RESTAURANTS + " WHERE id = ?",
                new String[]{String.valueOf(restaurantId)}
        );
        Restaurant restaurant = null;
        if (cursor.moveToFirst()) {
            restaurant = cursorToRestaurant(cursor);
        }
        cursor.close();
        return restaurant;
    }

    public List<Restaurant> searchRestaurants(String query) {
        List<Restaurant> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String like = "%" + query.trim() + "%";
        Cursor cursor = db.rawQuery(
                "SELECT id, name, cuisine_type, rating, delivery_time, delivery_fee, description, image_key FROM " + TABLE_RESTAURANTS +
                        " WHERE name LIKE ? OR cuisine_type LIKE ?",
                new String[]{like, like}
        );
        while (cursor.moveToNext()) {
            list.add(cursorToRestaurant(cursor));
        }
        cursor.close();
        return list;
    }

    private Restaurant cursorToRestaurant(Cursor c) {
        return new Restaurant(
                c.getInt(0), c.getString(1), c.getString(2), c.getDouble(3),
                c.getString(4), c.getDouble(5), c.getString(6), c.getString(7)
        );
    }

    // ==================== PRODUCTS ====================

    public List<Product> getPopularProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT p.id, p.restaurant_id, p.category_id, c.name, p.name, p.description, p.price, p.image_key, p.is_popular " +
                        "FROM " + TABLE_PRODUCTS + " p JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                        "WHERE p.is_popular = 1", null
        );
        while (cursor.moveToNext()) {
            list.add(cursorToProduct(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Product> getBestSellerProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT p.id, p.restaurant_id, p.category_id, c.name, p.name, p.description, p.price, p.image_key, p.is_popular " +
                        "FROM " + TABLE_PRODUCTS + " p JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                        "ORDER BY p.is_popular DESC, p.price DESC LIMIT 8", null
        );
        while (cursor.moveToNext()) {
            list.add(cursorToProduct(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Product> getProductsByRestaurant(int restaurantId) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT p.id, p.restaurant_id, p.category_id, c.name, p.name, p.description, p.price, p.image_key, p.is_popular " +
                        "FROM " + TABLE_PRODUCTS + " p JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                        "WHERE p.restaurant_id = ? ORDER BY c.id",
                new String[]{String.valueOf(restaurantId)}
        );
        while (cursor.moveToNext()) {
            list.add(cursorToProduct(cursor));
        }
        cursor.close();
        return list;
    }

    public List<Product> searchProducts(String query) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String like = "%" + query.trim() + "%";
        Cursor cursor = db.rawQuery(
                "SELECT p.id, p.restaurant_id, p.category_id, c.name, p.name, p.description, p.price, p.image_key, p.is_popular " +
                        "FROM " + TABLE_PRODUCTS + " p JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                        "WHERE p.name LIKE ? OR c.name LIKE ? OR p.description LIKE ?",
                new String[]{like, like, like}
        );
        while (cursor.moveToNext()) {
            list.add(cursorToProduct(cursor));
        }
        cursor.close();
        return list;
    }

    private Product cursorToProduct(Cursor c) {
        return new Product(
                c.getInt(0), c.getInt(1), c.getInt(2), c.getString(3),
                c.getString(4), c.getString(5), c.getDouble(6), c.getString(7), c.getInt(8) == 1
        );
    }

    // ==================== CART ====================

    public void addToCart(int userId, Product product) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, quantity FROM " + TABLE_CART + " WHERE user_id = ? AND product_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(product.getId())}
        );
        if (cursor.moveToFirst()) {
            int cartId = cursor.getInt(0);
            int newQty = cursor.getInt(1) + 1;
            ContentValues cv = new ContentValues();
            cv.put("quantity", newQty);
            db.update(TABLE_CART, cv, "id = ?", new String[]{String.valueOf(cartId)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("product_id", product.getId());
            cv.put("restaurant_id", product.getRestaurantId());
            cv.put("product_name", product.getName());
            cv.put("unit_price", product.getPrice());
            cv.put("quantity", 1);
            cv.put("image_key", product.getImageKey());
            db.insert(TABLE_CART, null, cv);
        }
        cursor.close();
    }

    public List<CartItem> getCartItems(int userId) {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, user_id, product_id, restaurant_id, product_name, unit_price, quantity, image_key FROM " +
                        TABLE_CART + " WHERE user_id = ?",
                new String[]{String.valueOf(userId)}
        );
        while (cursor.moveToNext()) {
            list.add(new CartItem(
                    cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getInt(3),
                    cursor.getString(4), cursor.getDouble(5), cursor.getInt(6), cursor.getString(7)
            ));
        }
        cursor.close();
        return list;
    }

    public int getCartItemCount(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(quantity) FROM " + TABLE_CART + " WHERE user_id = ?",
                new String[]{String.valueOf(userId)}
        );
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public void updateCartQuantity(int cartItemId, int newQuantity) {
        SQLiteDatabase db = getWritableDatabase();
        if (newQuantity <= 0) {
            db.delete(TABLE_CART, "id = ?", new String[]{String.valueOf(cartItemId)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("quantity", newQuantity);
            db.update(TABLE_CART, cv, "id = ?", new String[]{String.valueOf(cartItemId)});
        }
    }

    public void removeCartItem(int cartItemId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, "id = ?", new String[]{String.valueOf(cartItemId)});
    }

    public void clearCart(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, "user_id = ?", new String[]{String.valueOf(userId)});
    }

    // ==================== ORDERS ====================

    public long placeOrder(int userId, String customerName, String address, String phone,
                           String paymentMethod, double subtotal, double deliveryFee, double totalAmount,
                           List<CartItem> cartItems) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        long orderId = -1;
        try {
            String date = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(new Date());
            ContentValues orderCv = new ContentValues();
            orderCv.put("user_id", userId);
            orderCv.put("customer_name", customerName);
            orderCv.put("delivery_address", address);
            orderCv.put("phone", phone);
            orderCv.put("payment_method", paymentMethod);
            orderCv.put("subtotal", subtotal);
            orderCv.put("delivery_fee", deliveryFee);
            orderCv.put("total_amount", totalAmount);
            orderCv.put("status", "Pending");
            orderCv.put("order_date", date);

            orderId = db.insert(TABLE_ORDERS, null, orderCv);

            if (orderId != -1) {
                for (CartItem item : cartItems) {
                    ContentValues itemCv = new ContentValues();
                    itemCv.put("order_id", orderId);
                    itemCv.put("product_id", item.getProductId());
                    itemCv.put("product_name", item.getProductName());
                    itemCv.put("quantity", item.getQuantity());
                    itemCv.put("unit_price", item.getUnitPrice());
                    db.insert(TABLE_ORDER_ITEMS, null, itemCv);
                }
                db.delete(TABLE_CART, "user_id = ?", new String[]{String.valueOf(userId)});
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        return orderId;
    }

    public List<Order> getUserOrders(int userId) {
        List<Order> orders = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, user_id, customer_name, delivery_address, phone, payment_method, " +
                        "subtotal, delivery_fee, total_amount, status, order_date " +
                        "FROM " + TABLE_ORDERS + " WHERE user_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );
        while (cursor.moveToNext()) {
            Order order = new Order();
            order.setId(cursor.getInt(0));
            order.setUserId(cursor.getInt(1));
            order.setCustomerName(cursor.getString(2));
            order.setDeliveryAddress(cursor.getString(3));
            order.setPhone(cursor.getString(4));
            order.setPaymentMethod(cursor.getString(5));
            order.setSubtotal(cursor.getDouble(6));
            order.setDeliveryFee(cursor.getDouble(7));
            order.setTotalAmount(cursor.getDouble(8));
            order.setStatus(cursor.getString(9));
            order.setOrderDate(cursor.getString(10));
            order.setItems(getOrderItems(order.getId()));
            orders.add(order);
        }
        cursor.close();
        return orders;
    }

    private List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, order_id, product_id, product_name, quantity, unit_price FROM " +
                        TABLE_ORDER_ITEMS + " WHERE order_id = ?",
                new String[]{String.valueOf(orderId)}
        );
        while (cursor.moveToNext()) {
            items.add(new OrderItem(
                    cursor.getInt(0), cursor.getInt(1), cursor.getInt(2),
                    cursor.getString(3), cursor.getInt(4), cursor.getDouble(5)
            ));
        }
        cursor.close();
        return items;
    }
}
