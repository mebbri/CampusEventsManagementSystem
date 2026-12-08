
package com.group7.campusevents;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    TextView tvAdminWelcome;

    Button btnReviewEvents;
    Button btnManageCategories;
    Button btnViewReports;
    Button btnManageUsers;
    Button btnAdminLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvAdminWelcome = findViewById(R.id.tvAdminWelcome);

        btnReviewEvents = findViewById(R.id.btnReviewEvents);
        btnManageCategories = findViewById(R.id.btnManageCategories);
        btnViewReports = findViewById(R.id.btnViewReports);
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);

        SharedPreferences preferences =
                getSharedPreferences("CampusEvents", MODE_PRIVATE);

        String adminName =
                preferences.getString("currentUserName", "Administrator");

        tvAdminWelcome.setText("Welcome, " + adminName + "!");

        // Review event submissions
        btnReviewEvents.setOnClickListener(v -> {
            startActivity(new Intent(this,
                    ReviewEventSubmissionsActivity.class));
        });

        // Manage event categories
        btnManageCategories.setOnClickListener(v -> {
            startActivity(new Intent(this,
                    ManageEventCategoriesActivity.class));
        });

        // Reports and statistics
        btnViewReports.setOnClickListener(v -> {
            startActivity(new Intent(this,
                    AdminReportsActivity.class));
        });

        // Manage registered users
        btnManageUsers.setOnClickListener(v -> {
            startActivity(new Intent(this,
                    ManageUsersActivity.class));
        });

        // Logout
        btnAdminLogout.setOnClickListener(v -> {

            preferences.edit()
                    .remove("currentUserName")
                    .remove("currentUserEmail")
                    .remove("currentUserStudentId")
                    .remove("currentUserRole")
                    .apply();

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    MainActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }
}