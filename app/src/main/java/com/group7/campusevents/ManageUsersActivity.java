
package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class ManageUsersActivity extends AppCompatActivity {

    TextView tvTotalUsers, tvNoUsers;
    LinearLayout usersContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvNoUsers = findViewById(R.id.tvNoUsers);
        usersContainer = findViewById(R.id.usersContainer);

        loadUsers();
    }

    private void loadUsers() {

        usersContainer.removeAllViews();

        SharedPreferences preferences =
                getSharedPreferences("CampusEvents", MODE_PRIVATE);

        String accountsJson =
                preferences.getString("accounts", "[]");

        try {
            JSONArray accounts = new JSONArray(accountsJson);

            tvTotalUsers.setText(
                    "Total Registered Users: " + accounts.length()
            );

            if (accounts.length() == 0) {
                tvNoUsers.setText("No registered accounts found.");
                tvNoUsers.setVisibility(View.VISIBLE);
                return;
            }

            tvNoUsers.setVisibility(View.GONE);

            for (int i = 0; i < accounts.length(); i++) {

                JSONObject account = accounts.getJSONObject(i);

                String name = getAccountValue(
                        account, "name", "fullName"
                );

                String email = getAccountValue(
                        account, "email", "emailAddress"
                );

                String studentId = getAccountValue(
                        account, "studentId", "studentID"
                );

                String role = getAccountValue(
                        account, "role", "userRole"
                );

                TextView userCard = new TextView(this);

                userCard.setText(
                        "USER " + (i + 1) +
                                "\n\nFull Name: " + name +
                                "\nEmail: " + email +
                                "\nStudent ID: " + studentId +
                                "\nRole: " + role
                );

                userCard.setTextSize(16);
                userCard.setTextColor(0xFF183153);
                userCard.setPadding(20, 20, 20, 20);
                userCard.setBackgroundColor(0xFFFFFFFF);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 8, 0, 8);

                usersContainer.addView(userCard, params);
            }

        } catch (Exception e) {
            tvTotalUsers.setText("Unable to load users.");
            tvNoUsers.setText("Error: " + e.getMessage());
            tvNoUsers.setVisibility(View.VISIBLE);
        }
    }

    private String getAccountValue(
            JSONObject account, String firstKey, String secondKey) {

        String value = account.optString(firstKey, "");

        if (value.isEmpty()) {
            value = account.optString(secondKey, "");
        }

        if (value.isEmpty()) {
            value = "Not available";
        }

        return value;
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (usersContainer != null) {
            loadUsers();
        }
    }
}