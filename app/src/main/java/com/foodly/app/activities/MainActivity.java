package com.foodly.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.foodly.app.R;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.fragments.HomeFragment;
import com.foodly.app.fragments.OrdersFragment;
import com.foodly.app.fragments.ProfileFragment;
import com.foodly.app.fragments.SearchFragment;
import com.foodly.app.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main host activity managing bottom navigation (Home, Search, Orders, Profile) and the cart badge.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private TextView tvCartBadge;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        bottomNav = findViewById(R.id.bottomNavigation);
        tvCartBadge = findViewById(R.id.tvCartBadge);
        FrameLayout btnCart = findViewById(R.id.btnMainCart);

        btnCart.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                selected = new HomeFragment();
            } else if (id == R.id.nav_search) {
                selected = new SearchFragment();
            } else if (id == R.id.nav_orders) {
                selected = new OrdersFragment();
            } else if (id == R.id.nav_profile) {
                selected = new ProfileFragment();
            }
            if (selected != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, selected)
                        .commit();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    /**
     * Refreshes the cart item count badge from SQLite.
     */
    public void updateCartBadge() {
        int count = dbHelper.getCartItemCount(sessionManager.getUserId());
        if (count > 0) {
            tvCartBadge.setVisibility(View.VISIBLE);
            tvCartBadge.setText(String.valueOf(count));
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    /**
     * Allows fragments (e.g. Home search bar) to switch directly to the Search tab.
     */
    public void navigateToSearch() {
        bottomNav.setSelectedItemId(R.id.nav_search);
    }

    /**
     * Allows external screens (e.g. OrderConfirmation) to switch to Orders tab.
     */
    public void navigateToOrders() {
        bottomNav.setSelectedItemId(R.id.nav_orders);
    }
}
