
package com.group7.campusevents;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StudentDashboardActivity extends AppCompatActivity {

    Button btnBrowseEvents, btnMyRegistrations;
    Button btnNotifications, btnGiveFeedback;
    Button btnMyProfile, btnLogout;

    TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Connect buttons
        btnBrowseEvents = findViewById(R.id.btnBrowseEvents);
        btnMyRegistrations = findViewById(R.id.btnMyRegistrations);
        btnNotifications = findViewById(R.id.btnNotifications);
        btnGiveFeedback = findViewById(R.id.btnGiveFeedback);
        btnMyProfile = findViewById(R.id.btnMyProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // Connect welcome message
        tvWelcome = findViewById(R.id.tvWelcome);

        // Get logged-in user's information
        SharedPreferences preferences =
                getSharedPreferences("CampusEvents", MODE_PRIVATE);

        String currentUserEmail =
                preferences.getString("currentUserEmail", "");

        String userKey = currentUserEmail.toLowerCase();

        String userName = preferences.getString(
                "profileName_" + userKey,
                "Student"
        );

        tvWelcome.setText("Welcome, " + userName + "!");

        // Browse Events
        btnBrowseEvents.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    BrowseEventsActivity.class
            );
            startActivity(intent);
        });

        // My Registrations
        btnMyRegistrations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    MyRegistrationsActivity.class
            );
            startActivity(intent);
        });

        // Notifications
        btnNotifications.setOnClickListener(v -> {
            startActivity(new Intent(
                    StudentDashboardActivity.this,
                    NotificationsActivity.class
            ));
        });

        // Give Feedback
        btnGiveFeedback.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    FeedbackActivity.class
            );
            startActivity(intent);
        });

        // My Profile
        btnMyProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    MyProfileActivity.class
            );
            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentDashboardActivity.this,
                    MainActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh welcome name when returning from My Profile
        if (tvWelcome != null) {

            SharedPreferences preferences =
                    getSharedPreferences("CampusEvents", MODE_PRIVATE);

            String currentUserEmail =
                    preferences.getString("currentUserEmail", "");

            String userKey = currentUserEmail.toLowerCase();

            String userName = preferences.getString(
                    "profileName_" + userKey,
                    "Student"
            );

            tvWelcome.setText("Welcome, " + userName + "!");
        }
    }
}
