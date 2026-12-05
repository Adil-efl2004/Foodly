package com.foodly.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.foodly.app.R;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.models.CartItem;
import com.foodly.app.utils.CurrencyUtils;
import com.foodly.app.utils.SessionManager;
import com.foodly.app.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * Checkout screen for entering delivery details, selecting payment method, and placing an order.
 */
public class CheckoutActivity extends AppCompatActivity {

    private static final double DELIVERY_FEE = 15.0;

    private TextInputEditText etName, etAddress, etPhone;
    private RadioGroup rgPayment;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private List<CartItem> cartItems;
    private double subtotal = 0;
    private double total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        cartItems = dbHelper.getCartItems(sessionManager.getUserId());
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnCheckoutBack);
        etName = findViewById(R.id.etCheckoutName);
        etAddress = findViewById(R.id.etCheckoutAddress);
        etPhone = findViewById(R.id.etCheckoutPhone);
        rgPayment = findViewById(R.id.rgPaymentMethod);
        TextView tvSummary = findViewById(R.id.tvCheckoutItemsSummary);
        TextView tvSubtotal = findViewById(R.id.tvCheckoutSubtotal);
        TextView tvFee = findViewById(R.id.tvCheckoutFee);
        TextView tvTotal = findViewById(R.id.tvCheckoutTotal);
        MaterialButton btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        btnBack.setOnClickListener(v -> finish());

        etName.setText(sessionManager.getUserName());
        etAddress.setText(sessionManager.getUserAddress());

        StringBuilder summaryBuilder = new StringBuilder();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            subtotal += item.getTotalPrice();
            summaryBuilder.append(item.getQuantity()).append("x ").append(item.getProductName())
                    .append(" (").append(CurrencyUtils.formatMAD(item.getTotalPrice())).append(")");
            if (i < cartItems.size() - 1) summaryBuilder.append("\n");
        }
        total = subtotal + DELIVERY_FEE;

        tvSummary.setText(summaryBuilder.toString());
        tvSubtotal.setText(CurrencyUtils.formatMAD(subtotal));
        tvFee.setText(CurrencyUtils.formatMAD(DELIVERY_FEE));
        tvTotal.setText(CurrencyUtils.formatMAD(total));

        btnPlaceOrder.setOnClickListener(v -> submitOrder());
    }

    private void submitOrder() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

        if (!ValidationUtils.isNotEmpty(name)) {
            etName.setError("Customer name is required");
            etName.requestFocus();
            return;
        }
        if (!ValidationUtils.isNotEmpty(address)) {
            etAddress.setError("Delivery address is required");
            etAddress.requestFocus();
            return;
        }
        if (!ValidationUtils.isValidPhone(phone)) {
            etPhone.setError("Enter a valid phone number");
            etPhone.requestFocus();
            return;
        }

        int selectedId = rgPayment.getCheckedRadioButtonId();
        RadioButton rb = findViewById(selectedId);
        String paymentMethod = rb != null ? rb.getText().toString() : "Cash on Delivery";

        long orderId = dbHelper.placeOrder(
                sessionManager.getUserId(), name, address, phone, paymentMethod,
                subtotal, DELIVERY_FEE, total, cartItems
        );

        if (orderId != -1) {
            Intent intent = new Intent(CheckoutActivity.this, OrderConfirmationActivity.class);
            intent.putExtra(OrderConfirmationActivity.EXTRA_ORDER_ID, orderId);
            intent.putExtra(OrderConfirmationActivity.EXTRA_ORDER_TOTAL, total);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Failed to place order. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
