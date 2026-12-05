package com.foodly.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.adapters.ProductAdapter;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.models.Product;
import com.foodly.app.models.Restaurant;
import com.foodly.app.utils.CurrencyUtils;
import com.foodly.app.utils.ImageLoader;
import com.foodly.app.utils.ImageUtils;
import com.foodly.app.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

/**
 * Displays restaurant hero banner, metadata, description, and menu items with Add to Cart functionality.
 */
public class RestaurantDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_RESTAURANT_ID = "extra_restaurant_id";

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private MaterialButton btnViewCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_details);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        int restaurantId = getIntent().getIntExtra(EXTRA_RESTAURANT_ID, -1);
        Restaurant restaurant = dbHelper.getRestaurantById(restaurantId);
        if (restaurant == null) {
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnDetailsBack);
        ImageView ivCover = findViewById(R.id.ivDetailsCover);
        TextView tvName = findViewById(R.id.tvDetailsName);
        TextView tvRating = findViewById(R.id.tvDetailsRating);
        TextView tvTime = findViewById(R.id.tvDetailsTime);
        TextView tvFee = findViewById(R.id.tvDetailsFee);
        TextView tvDesc = findViewById(R.id.tvDetailsDesc);
        RecyclerView rvMenu = findViewById(R.id.rvRestaurantMenu);
        btnViewCart = findViewById(R.id.btnDetailsViewCart);

        btnBack.setOnClickListener(v -> finish());
        ImageLoader.load(this, ImageUtils.getDrawableForKey(restaurant.getImageKey()), ivCover, 900, 480);
        tvName.setText(restaurant.getName());
        tvRating.setText(String.format(Locale.US, "%.1f", restaurant.getRating()));
        tvTime.setText(restaurant.getDeliveryTime());
        tvFee.setText(CurrencyUtils.formatMAD(restaurant.getDeliveryFee()) + " delivery");
        tvDesc.setText(restaurant.getDescription());

        List<Product> menu = dbHelper.getProductsByRestaurant(restaurantId);
        rvMenu.setLayoutManager(new LinearLayoutManager(this));
        rvMenu.setNestedScrollingEnabled(false);
        ProductAdapter adapter = new ProductAdapter(this, menu, product -> {
            dbHelper.addToCart(sessionManager.getUserId(), product);
            Toast.makeText(this, product.getName() + " added to basket", Toast.LENGTH_SHORT).show();
            updateCartButton();
        });
        rvMenu.setAdapter(adapter);

        btnViewCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartButton();
    }

    private void updateCartButton() {
        int count = dbHelper.getCartItemCount(sessionManager.getUserId());
        if (count > 0) {
            btnViewCart.setVisibility(View.VISIBLE);
            btnViewCart.setText("View Basket (" + count + ")");
        } else {
            btnViewCart.setVisibility(View.GONE);
        }
    }
}
