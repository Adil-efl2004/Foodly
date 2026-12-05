package com.foodly.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.foodly.app.R;
import com.foodly.app.utils.CurrencyUtils;
import com.google.android.material.button.MaterialButton;

/**
 * Displays order confirmation details after a successful checkout.
 */
public class OrderConfirmationActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER_ID = "extra_order_id";
    public static final String EXTRA_ORDER_TOTAL = "extra_order_total";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        long orderId = getIntent().getLongExtra(EXTRA_ORDER_ID, 0);
        double total = getIntent().getDoubleExtra(EXTRA_ORDER_TOTAL, 0.0);

        TextView tvOrderNumber = findViewById(R.id.tvConfirmOrderId);
        TextView tvOrderTotal = findViewById(R.id.tvConfirmOrderTotal);
        MaterialButton btnBackHome = findViewById(R.id.btnConfirmBackHome);

        tvOrderNumber.setText("Order #" + orderId);
        tvOrderTotal.setText("Total Paid: " + CurrencyUtils.formatMAD(total));

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(OrderConfirmationActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
