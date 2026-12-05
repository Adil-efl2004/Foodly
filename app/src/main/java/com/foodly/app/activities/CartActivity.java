package com.foodly.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.adapters.CartAdapter;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.models.CartItem;
import com.foodly.app.utils.CurrencyUtils;
import com.foodly.app.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Shopping cart screen with quantity controls, item removal, and automatic total calculation.
 */
public class CartActivity extends AppCompatActivity {

    private static final double DEFAULT_DELIVERY_FEE = 15.0;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private CartAdapter cartAdapter;
    private RecyclerView rvCart;
    private LinearLayout emptyState, summaryLayout;
    private TextView tvSubtotal, tvDeliveryFee, tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        ImageButton btnBack = findViewById(R.id.btnCartBack);
        rvCart = findViewById(R.id.rvCartItems);
        emptyState = findViewById(R.id.cartEmptyState);
        summaryLayout = findViewById(R.id.cartSummaryLayout);
        tvSubtotal = findViewById(R.id.tvCartSubtotal);
        tvDeliveryFee = findViewById(R.id.tvCartDeliveryFee);
        tvTotal = findViewById(R.id.tvCartTotal);
        MaterialButton btnCheckout = findViewById(R.id.btnProceedCheckout);

        btnBack.setOnClickListener(v -> finish());

        rvCart.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(this, dbHelper.getCartItems(sessionManager.getUserId()), new CartAdapter.OnCartActionListener() {
            @Override
            public void onIncrease(CartItem item) {
                dbHelper.updateCartQuantity(item.getId(), item.getQuantity() + 1);
                refreshCart();
            }

            @Override
            public void onDecrease(CartItem item) {
                dbHelper.updateCartQuantity(item.getId(), item.getQuantity() - 1);
                refreshCart();
            }

            @Override
            public void onRemove(CartItem item) {
                dbHelper.removeCartItem(item.getId());
                refreshCart();
            }
        });
        rvCart.setAdapter(cartAdapter);

        btnCheckout.setOnClickListener(v -> {
            if (!dbHelper.getCartItems(sessionManager.getUserId()).isEmpty()) {
                startActivity(new Intent(CartActivity.this, CheckoutActivity.class));
            }
        });

        refreshCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshCart();
    }

    private void refreshCart() {
        List<CartItem> items = dbHelper.getCartItems(sessionManager.getUserId());
        cartAdapter.updateList(items);

        if (items.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvCart.setVisibility(View.GONE);
            summaryLayout.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvCart.setVisibility(View.VISIBLE);
            summaryLayout.setVisibility(View.VISIBLE);

            double subtotal = 0;
            for (CartItem item : items) {
                subtotal += item.getTotalPrice();
            }
            double total = subtotal + DEFAULT_DELIVERY_FEE;

            tvSubtotal.setText(CurrencyUtils.formatMAD(subtotal));
            tvDeliveryFee.setText(CurrencyUtils.formatMAD(DEFAULT_DELIVERY_FEE));
            tvTotal.setText(CurrencyUtils.formatMAD(total));
        }
    }
}
