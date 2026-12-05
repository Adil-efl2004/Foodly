package com.foodly.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.models.Order;
import com.foodly.app.models.OrderItem;
import com.foodly.app.utils.CurrencyUtils;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final Context context;
    private List<Order> orders;

    public OrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders = orders;
    }

    public void updateList(List<Order> newOrders) {
        this.orders = newOrders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.tvOrderId.setText("Order #" + order.getId());
        holder.tvDate.setText(order.getOrderDate());
        holder.tvTotal.setText(CurrencyUtils.formatMAD(order.getTotalAmount()));
        holder.tvStatus.setText(order.getStatus());

        StringBuilder sb = new StringBuilder();
        if (order.getItems() != null) {
            for (int i = 0; i < order.getItems().size(); i++) {
                OrderItem item = order.getItems().get(i);
                sb.append(item.getQuantity()).append("x ").append(item.getProductName());
                if (i < order.getItems().size() - 1) sb.append(", ");
            }
        }
        holder.tvItems.setText(sb.toString());

        int statusColor = R.color.warning;
        if ("Delivered".equalsIgnoreCase(order.getStatus())) {
            statusColor = R.color.success;
        } else if ("On the way".equalsIgnoreCase(order.getStatus())) {
            statusColor = R.color.info;
        }
        holder.tvStatus.setTextColor(ContextCompat.getColor(context, statusColor));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvDate, tvItems, tvTotal, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvDate = itemView.findViewById(R.id.tvOrderDate);
            tvItems = itemView.findViewById(R.id.tvOrderItems);
            tvTotal = itemView.findViewById(R.id.tvOrderTotal);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
        }
    }
}
