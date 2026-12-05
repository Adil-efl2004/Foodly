package com.foodly.app.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.foodly.app.R;
import com.foodly.app.activities.LoginActivity;
import com.foodly.app.database.DatabaseHelper;
import com.foodly.app.utils.SessionManager;
import com.foodly.app.utils.ValidationUtils;
import com.google.android.material.button.MaterialButton;

/**
 * User profile screen with edit profile dialog and logout functionality.
 */
public class ProfileFragment extends Fragment {

    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;
    private TextView tvName, tvEmail, tvAddress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(requireContext());
        dbHelper = DatabaseHelper.getInstance(requireContext());

        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvAddress = view.findViewById(R.id.tvProfileAddress);
        MaterialButton btnEdit = view.findViewById(R.id.btnEditProfile);
        MaterialButton btnLogout = view.findViewById(R.id.btnLogout);

        bindUserData();

        btnEdit.setOnClickListener(v -> showEditProfileDialog());
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void bindUserData() {
        tvName.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());
        tvAddress.setText(sessionManager.getUserAddress());
    }

    private void showEditProfileDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 8);

        final EditText etName = new EditText(requireContext());
        etName.setHint("Full Name");
        etName.setText(sessionManager.getUserName());
        layout.addView(etName);

        final EditText etAddress = new EditText(requireContext());
        etAddress.setHint("Delivery Address");
        etAddress.setText(sessionManager.getUserAddress());
        layout.addView(etAddress);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newAddress = etAddress.getText().toString().trim();
                    if (!ValidationUtils.isNotEmpty(newName) || !ValidationUtils.isNotEmpty(newAddress)) {
                        Toast.makeText(requireContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (dbHelper.updateUserProfile(sessionManager.getUserId(), newName, newAddress)) {
                        sessionManager.updateUserProfile(newName, newAddress);
                        bindUserData();
                        Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
