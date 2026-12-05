package com.foodly.app.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodly.app.R;
import com.foodly.app.activities.MainActivity;
import com.foodly.app.activities.RestaurantDetailsActivity;
import com.foodly.app.adapters.CategoryAdapter;
import com.foodly.app.adapters.PopularDishAdapter;
import com.foodly.app.adapters.RestaurantAdapter;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.models.Category;
import com.foodly.app.models.Product;
import com.foodly.app.models.Restaurant;
import com.foodly.app.utils.ImageLoader;
import com.foodly.app.utils.SessionManager;
import com.foodly.app.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Redesigned Home screen featuring location selector, search bar, promotional banner,
 * categories, recommended dishes, best sellers, and popular restaurants.
 */
public class HomeFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private RestaurantAdapter restaurantAdapter;
    private List<Restaurant> allRestaurants;
    private TextView tvAddress;
    private String selectedCategory = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());

        LinearLayout locationSelector = view.findViewById(R.id.homeLocationSelector);
        TextView tvWelcome = view.findViewById(R.id.tvHomeWelcome);
        tvAddress = view.findViewById(R.id.tvHomeAddress);
        LinearLayout searchBar = view.findViewById(R.id.homeSearchBar);
        ImageView ivPromoBanner = view.findViewById(R.id.ivPromoBanner);
        MaterialButton btnPromoOrder = view.findViewById(R.id.btnPromoOrder);

        RecyclerView rvCategories = view.findViewById(R.id.rvCategories);
        RecyclerView rvRecommended = view.findViewById(R.id.rvPopularDishes);
        RecyclerView rvBestSellers = view.findViewById(R.id.rvBestSellers);
        RecyclerView rvRestaurants = view.findViewById(R.id.rvRestaurants);

        tvWelcome.setText("Good appetite, " + sessionManager.getUserName());
        tvAddress.setText(sessionManager.getUserAddress());

        // Load promo banner off-thread
        ImageLoader.load(requireContext(), R.drawable.img_promo_banner, ivPromoBanner, 800, 420);

        locationSelector.setOnClickListener(v -> showLocationDialog());

        searchBar.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSearch();
            }
        });

        btnPromoOrder.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSearch();
            }
        });

        // Categories
        List<Category> categories = dbHelper.getAllCategories();
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setHasFixedSize(true);
        CategoryAdapter categoryAdapter = new CategoryAdapter(requireContext(), categories, category -> {
            if (category.getName().equals(selectedCategory)) {
                selectedCategory = null;
                restaurantAdapter.updateList(allRestaurants);
            } else {
                selectedCategory = category.getName();
                filterRestaurantsByCategory(selectedCategory);
            }
        });
        rvCategories.setAdapter(categoryAdapter);

        // Recommended Dishes
        List<Product> recommendedDishes = dbHelper.getPopularProducts();
        rvRecommended.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvRecommended.setHasFixedSize(true);
        PopularDishAdapter recommendedAdapter = new PopularDishAdapter(requireContext(), recommendedDishes, this::addDishToCart);
        rvRecommended.setAdapter(recommendedAdapter);

        // Best Sellers
        List<Product> bestSellers = dbHelper.getBestSellerProducts();
        rvBestSellers.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvBestSellers.setHasFixedSize(true);
        PopularDishAdapter bestSellersAdapter = new PopularDishAdapter(requireContext(), bestSellers, this::addDishToCart);
        rvBestSellers.setAdapter(bestSellersAdapter);

        // Popular Restaurants
        allRestaurants = dbHelper.getAllRestaurants();
        rvRestaurants.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRestaurants.setNestedScrollingEnabled(false);
        restaurantAdapter = new RestaurantAdapter(requireContext(), allRestaurants, restaurant -> {
            Intent intent = new Intent(requireContext(), RestaurantDetailsActivity.class);
            intent.putExtra(RestaurantDetailsActivity.EXTRA_RESTAURANT_ID, restaurant.getId());
            startActivity(intent);
        });
        rvRestaurants.setAdapter(restaurantAdapter);

        return view;
    }

    private void addDishToCart(Product product) {
        dbHelper.addToCart(sessionManager.getUserId(), product);
        Toast.makeText(requireContext(), product.getName() + " added to basket", Toast.LENGTH_SHORT).show();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateCartBadge();
        }
    }

    private void showLocationDialog() {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 8);

        final EditText etAddress = new EditText(requireContext());
        etAddress.setHint("Enter delivery address");
        etAddress.setText(sessionManager.getUserAddress());
        container.addView(etAddress);

        new AlertDialog.Builder(requireContext())
                .setTitle("Delivery Address")
                .setView(container)
                .setPositiveButton("Update", (dialog, which) -> {
                    String newAddress = etAddress.getText().toString().trim();
                    if (!ValidationUtils.isNotEmpty(newAddress)) {
                        Toast.makeText(requireContext(), "Address cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (dbHelper.updateUserProfile(sessionManager.getUserId(), sessionManager.getUserName(), newAddress)) {
                        sessionManager.updateUserProfile(sessionManager.getUserName(), newAddress);
                        tvAddress.setText(newAddress);
                        Toast.makeText(requireContext(), "Delivery address updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void filterRestaurantsByCategory(String categoryName) {
        List<Restaurant> filtered = new ArrayList<>();
        for (Restaurant r : allRestaurants) {
            if (r.getCuisineType().toLowerCase().contains(categoryName.toLowerCase())) {
                filtered.add(r);
            }
        }
        restaurantAdapter.updateList(filtered.isEmpty() ? allRestaurants : filtered);
    }
}
