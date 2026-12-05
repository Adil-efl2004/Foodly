package com.foodly.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.foodly.app.adapters.ProductAdapter;
import com.foodly.app.adapters.RestaurantAdapter;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.models.Product;
import com.foodly.app.models.Restaurant;
import com.foodly.app.utils.SessionManager;

import java.util.List;

/**
 * Dynamic search screen for filtering restaurants, food items, and categories in real time.
 */
public class SearchFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private RestaurantAdapter restaurantAdapter;
    private ProductAdapter productAdapter;
    private TextView tvRestaurantsHeader, tvProductsHeader, tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search, container, false);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = new SessionManager(requireContext());

        EditText etSearch = view.findViewById(R.id.etSearchQuery);
        tvRestaurantsHeader = view.findViewById(R.id.tvSearchRestaurantsHeader);
        tvProductsHeader = view.findViewById(R.id.tvSearchProductsHeader);
        tvEmpty = view.findViewById(R.id.tvSearchEmpty);

        RecyclerView rvRestaurants = view.findViewById(R.id.rvSearchRestaurants);
        RecyclerView rvProducts = view.findViewById(R.id.rvSearchProducts);

        rvRestaurants.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRestaurants.setNestedScrollingEnabled(false);
        restaurantAdapter = new RestaurantAdapter(requireContext(), dbHelper.getAllRestaurants(), restaurant -> {
            Intent intent = new Intent(requireContext(), RestaurantDetailsActivity.class);
            intent.putExtra(RestaurantDetailsActivity.EXTRA_RESTAURANT_ID, restaurant.getId());
            startActivity(intent);
        });
        rvRestaurants.setAdapter(restaurantAdapter);

        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProducts.setNestedScrollingEnabled(false);
        productAdapter = new ProductAdapter(requireContext(), dbHelper.getPopularProducts(), product -> {
            dbHelper.addToCart(sessionManager.getUserId(), product);
            Toast.makeText(requireContext(), product.getName() + " added to cart", Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateCartBadge();
            }
        });
        rvProducts.setAdapter(productAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            List<Restaurant> allR = dbHelper.getAllRestaurants();
            List<Product> popP = dbHelper.getPopularProducts();
            restaurantAdapter.updateList(allR);
            productAdapter.updateList(popP);
            tvRestaurantsHeader.setVisibility(View.VISIBLE);
            tvProductsHeader.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
            return;
        }

        List<Restaurant> restaurants = dbHelper.searchRestaurants(query);
        List<Product> products = dbHelper.searchProducts(query);

        restaurantAdapter.updateList(restaurants);
        productAdapter.updateList(products);

        tvRestaurantsHeader.setVisibility(restaurants.isEmpty() ? View.GONE : View.VISIBLE);
        tvProductsHeader.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
        tvEmpty.setVisibility(restaurants.isEmpty() && products.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
