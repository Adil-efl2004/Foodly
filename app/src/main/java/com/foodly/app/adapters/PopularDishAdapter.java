package com.foodly.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.models.Product;
import com.foodly.app.utils.CurrencyUtils;
import com.foodly.app.utils.ImageLoader;
import com.foodly.app.utils.ImageUtils;

import java.util.List;

public class PopularDishAdapter extends RecyclerView.Adapter<PopularDishAdapter.ViewHolder> {

    public interface OnDishClickListener {
        void onAddDish(Product product);
    }

    private final Context context;
    private final List<Product> dishes;
    private final OnDishClickListener listener;

    public PopularDishAdapter(Context context, List<Product> dishes, OnDishClickListener listener) {
        this.context = context;
        this.dishes = dishes;
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return dishes.get(position).getId();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_popular_dish, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = dishes.get(position);
        holder.tvName.setText(p.getName());
        holder.tvCategory.setText(p.getCategoryName());
        holder.tvPrice.setText(CurrencyUtils.formatMAD(p.getPrice()));
        ImageLoader.load(context, ImageUtils.getDrawableForKey(p.getImageKey()), holder.ivImage, 320, 220);
        holder.btnAdd.setOnClickListener(v -> listener.onAddDish(p));
    }

    @Override
    public int getItemCount() {
        return dishes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvCategory, tvPrice;
        ImageButton btnAdd;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivDishImage);
            tvName = itemView.findViewById(R.id.tvDishName);
            tvCategory = itemView.findViewById(R.id.tvDishCategory);
            tvPrice = itemView.findViewById(R.id.tvDishPrice);
            btnAdd = itemView.findViewById(R.id.btnAddDish);
        }
    }
}
