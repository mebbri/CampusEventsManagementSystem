
package com.group7.campusevents;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class OrganizerDashboardActivity extends AppCompatActivity {

    Button btnAddEvent, btnManageEvents;
    Button btnViewParticipants, btnOrganizerLogout;

    TextView tvNoCreatedEvents;
    LinearLayout createdEventsContainer;

    SharedPreferences preferences;
    String organizerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organizer_dashboard);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        organizerEmail = preferences.getString("currentUserEmail", "");

        btnAddEvent = findViewById(R.id.btnAddEvent);
        btnManageEvents = findViewById(R.id.btnManageEvents);
        btnViewParticipants = findViewById(R.id.btnViewParticipants);
        btnOrganizerLogout = findViewById(R.id.btnOrganizerLogout);

        tvNoCreatedEvents = findViewById(R.id.tvNoCreatedEvents);
        createdEventsContainer = findViewById(R.id.createdEventsContainer);

        btnAddEvent.setOnClickListener(v -> {
            Intent intent = new Intent(
                    OrganizerDashboardActivity.this,
                    AddEventActivity.class
            );
            startActivity(intent);
        });

        btnManageEvents.setOnClickListener(v -> {
            Intent intent = new Intent(
                    OrganizerDashboardActivity.this,
                    ManageEventsActivity.class
            );
            startActivity(intent);
        });

        btnViewParticipants.setOnClickListener(v -> {
            Intent intent = new Intent(
                    OrganizerDashboardActivity.this,
                    ViewParticipantsActivity.class
            );
            startActivity(intent);
        });

        btnOrganizerLogout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    OrganizerDashboardActivity.this,
                    MainActivity.class
            );

            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_NEW_TASK);

            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCreatedEvents();
    }

    private void loadCreatedEvents() {

        createdEventsContainer.removeAllViews();

        String eventsData = preferences.getString("events", "[]");

        try {
            JSONArray eventsArray = new JSONArray(eventsData);

            int displayedCount = 0;

            for (int i = 0; i < eventsArray.length(); i++) {

                JSONObject event = eventsArray.getJSONObject(i);

                String eventOrganizer =
                        event.optString("organizerEmail", "");

                // Show only events created by this organizer
                if (!eventOrganizer.equalsIgnoreCase(organizerEmail)) {
                    continue;
                }

                String title = event.optString("title", "Untitled Event");
                String category = event.optString("category", "Not specified");
                String date = event.optString("date", "Not specified");
                String location = event.optString("location", "Not specified");
                String status = event.optString("status", "Pending");

                addEventCard(title, category, date, location, status);

                displayedCount++;
            }

            if (displayedCount == 0) {
                tvNoCreatedEvents.setVisibility(View.VISIBLE);
                tvNoCreatedEvents.setText(
                        "You have not created any events yet."
                );
            } else {
                tvNoCreatedEvents.setVisibility(View.GONE);
            }

        } catch (Exception e) {
            tvNoCreatedEvents.setVisibility(View.VISIBLE);
            tvNoCreatedEvents.setText(
                    "Unable to load your events."
            );
        }
    }

    private void addEventCard(
            String title,
            String category,
            String date,
            String location,
            String status
    ) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 16, 16, 16);
        card.setBackgroundResource(R.drawable.bg_input_field);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 8, 0, 12);
        card.setLayoutParams(cardParams);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(18);
        tvTitle.setTextColor(0xFF173B70);
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

        card.addView(tvTitle);

        addDetail(card, "Category: " + category);
        addDetail(card, "Date: " + date);
        addDetail(card, "Venue: " + location);

        TextView tvStatus = new TextView(this);
        tvStatus.setText("Status: " + status);
        tvStatus.setTextSize(14);
        tvStatus.setTypeface(null, android.graphics.Typeface.BOLD);
        tvStatus.setPadding(0, 10, 0, 0);

        if (status.equalsIgnoreCase("Approved")) {
            tvStatus.setTextColor(0xFF16803C);
        } else if (status.equalsIgnoreCase("Rejected")) {
            tvStatus.setTextColor(0xFFB3261E);
        } else {
            tvStatus.setTextColor(0xFFB26A00);
        }

        card.addView(tvStatus);

        createdEventsContainer.addView(card);
    }

    private void addDetail(LinearLayout card, String detail) {

        TextView textView = new TextView(this);
        textView.setText(detail);
        textView.setTextSize(14);
        textView.setTextColor(0xFF172B4D);
        textView.setPadding(0, 7, 0, 0);

        card.addView(textView);
    }
}
