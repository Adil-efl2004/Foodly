package com.foodly.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.adapters.OrderAdapter;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.models.Order;
import com.foodly.app.utils.SessionManager;

import java.util.List;

/**
 * Displays the user's past and active orders from SQLite.
 */
public class OrdersFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private OrderAdapter orderAdapter;
    private LinearLayout emptyState;
    private RecyclerView rvOrders;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());

        rvOrders = view.findViewById(R.id.rvOrders);
        emptyState = view.findViewById(R.id.ordersEmptyState);

        rvOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        orderAdapter = new OrderAdapter(requireContext(), dbHelper.getUserOrders(sessionManager.getUserId()));
        rvOrders.setAdapter(orderAdapter);

        loadOrders();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        List<Order> orders = dbHelper.getUserOrders(sessionManager.getUserId());
        orderAdapter.updateList(orders);
        if (orders.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            rvOrders.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            rvOrders.setVisibility(View.VISIBLE);
        }
    }
}
