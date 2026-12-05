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

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    private final Context context;
    private List<Product> products;
    private final OnAddToCartListener listener;

    public ProductAdapter(Context context, List<Product> products, OnAddToCartListener listener) {
        this.context = context;
        this.products = products;
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return products.get(position).getId();
    }

    public void updateList(List<Product> newList) {
        this.products = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product p = products.get(position);
        holder.tvName.setText(p.getName());
        holder.tvDesc.setText(p.getDescription());
        holder.tvCategory.setText(p.getCategoryName());
        holder.tvPrice.setText(CurrencyUtils.formatMAD(p.getPrice()));
        ImageLoader.load(context, ImageUtils.getDrawableForKey(p.getImageKey()), holder.ivImage, 200, 200);

        holder.btnAdd.setOnClickListener(v -> listener.onAddToCart(p));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvDesc, tvCategory, tvPrice;
        ImageButton btnAdd;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivProductImage);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvDesc = itemView.findViewById(R.id.tvProductDesc);
            tvCategory = itemView.findViewById(R.id.tvProductCategory);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            btnAdd = itemView.findViewById(R.id.btnAddProduct);
        }
    }
}
