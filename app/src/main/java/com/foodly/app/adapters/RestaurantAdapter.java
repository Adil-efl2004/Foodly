package com.foodly.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.models.Restaurant;
import com.foodly.app.utils.CurrencyUtils;
import com.foodly.app.utils.ImageLoader;
import com.foodly.app.utils.ImageUtils;

import java.util.List;
import java.util.Locale;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.ViewHolder> {

    public interface OnRestaurantClickListener {
        void onRestaurantClick(Restaurant restaurant);
    }

    private final Context context;
    private List<Restaurant> restaurants;
    private final OnRestaurantClickListener listener;

    public RestaurantAdapter(Context context, List<Restaurant> restaurants, OnRestaurantClickListener listener) {
        this.context = context;
        this.restaurants = restaurants;
        this.listener = listener;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return restaurants.get(position).getId();
    }

    public void updateList(List<Restaurant> newList) {
        this.restaurants = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_restaurant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Restaurant r = restaurants.get(position);
        holder.tvName.setText(r.getName());
        holder.tvCuisine.setText(r.getCuisineType());
        holder.tvRating.setText(String.format(Locale.US, "%.1f", r.getRating()));
        holder.tvTime.setText(r.getDeliveryTime());
        holder.tvFee.setText(CurrencyUtils.formatMAD(r.getDeliveryFee()) + " delivery");
        ImageLoader.load(context, ImageUtils.getDrawableForKey(r.getImageKey()), holder.ivCover, 640, 360);

        holder.itemView.setOnClickListener(v -> listener.onRestaurantClick(r));
    }

    @Override
    public int getItemCount() {
        return restaurants.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvName, tvCuisine, tvRating, tvTime, tvFee;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivRestaurantCover);
            tvName = itemView.findViewById(R.id.tvRestaurantName);
            tvCuisine = itemView.findViewById(R.id.tvRestaurantCuisine);
            tvRating = itemView.findViewById(R.id.tvRestaurantRating);
            tvTime = itemView.findViewById(R.id.tvRestaurantTime);
            tvFee = itemView.findViewById(R.id.tvRestaurantFee);
        }
    }
}
