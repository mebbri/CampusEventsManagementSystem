package com.group7.campusevents;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class BrowseEventsActivity extends AppCompatActivity {

    EditText etSearchEvent;
    LinearLayout eventsContainer;
    TextView tvNoEvents;

    ArrayList<JSONObject> approvedEvents = new ArrayList<>();

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browse_events);

        etSearchEvent = findViewById(R.id.etSearchEvent);
        eventsContainer = findViewById(R.id.eventsContainer);
        tvNoEvents = findViewById(R.id.tvNoEvents);

        preferences = getSharedPreferences(
                "CampusEvents", MODE_PRIVATE
        );

        etSearchEvent.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                displayEvents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadApprovedEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (eventsContainer != null) {
            loadApprovedEvents();
        }
    }

    // Load only Administrator-approved events
    private void loadApprovedEvents() {

        approvedEvents.clear();

        String savedEvents =
                preferences.getString("events", "[]");

        try {

            JSONArray eventsArray = new JSONArray(savedEvents);

            for (int i = 0; i < eventsArray.length(); i++) {

                JSONObject event = eventsArray.getJSONObject(i);

                String status = event.optString(
                        "status", "Pending"
                );

                if (status.equalsIgnoreCase("Approved")) {
                    approvedEvents.add(event);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        displayEvents(etSearchEvent.getText().toString());
    }

    // Search by title, category, date and venue
    private void displayEvents(String searchText) {

        eventsContainer.removeAllViews();

        String search = searchText.trim().toLowerCase();

        int displayedCount = 0;

        for (JSONObject event : approvedEvents) {

            String title = event.optString("title", "");
            String category = event.optString("category", "");
            String date = event.optString("date", "");
            String location = event.optString("location", "");
            String description = event.optString("description", "");

            boolean matchesSearch =
                    title.toLowerCase().contains(search)
                            || category.toLowerCase().contains(search)
                            || date.toLowerCase().contains(search)
                            || location.toLowerCase().contains(search);

            if (matchesSearch) {

                addEventCard(event);
                displayedCount++;
            }
        }

        if (displayedCount == 0) {

            tvNoEvents.setVisibility(View.VISIBLE);

            if (approvedEvents.isEmpty()) {

                tvNoEvents.setText(
                        "No approved events are available yet."
                );

            } else {

                tvNoEvents.setText(
                        "No events match your search."
                );
            }

        } else {

            tvNoEvents.setVisibility(View.GONE);
        }
    }

    // Create event card
    private void addEventCard(JSONObject event) {

        String title = event.optString(
                "title", "Untitled Event"
        );

        String category = event.optString(
                "category", "Not specified"
        );

        String description = event.optString(
                "description", ""
        );

        String date = event.optString(
                "date", ""
        );

        String location = event.optString(
                "location", ""
        );

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16), dp(16), dp(16), dp(16)
        );

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(12));

        card.setBackground(background);
        card.setElevation(dp(3));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(16);

        card.setLayoutParams(cardParams);

        // Event title
        TextView tvTitle = new TextView(this);

        tvTitle.setText(title);
        tvTitle.setTextColor(Color.rgb(23, 59, 112));
        tvTitle.setTextSize(18);
        tvTitle.setTypeface(null, Typeface.BOLD);

        card.addView(tvTitle);

        // Event category
        addDetail(card, "Category: " + category);

        // Event description
        if (!description.isEmpty()) {
            addDetail(card, "Description: " + description);
        }

        // Event date
        if (!date.isEmpty()) {
            addDetail(card, "Date: " + date);
        }

        // Event venue
        if (!location.isEmpty()) {
            addDetail(card, "Venue: " + location);
        }

        // Registration button
        Button btnRegister = new Button(this);

        btnRegister.setText("REGISTER");
        btnRegister.setTextColor(Color.WHITE);

        btnRegister.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(23, 59, 112)
                )
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(50)
                );

        buttonParams.topMargin = dp(12);

        btnRegister.setLayoutParams(buttonParams);

        btnRegister.setOnClickListener(v -> {
            openRegistrationPage(title);
        });

        card.addView(btnRegister);

        eventsContainer.addView(card);
    }

    // Add event detail text
    private void addDetail(
            LinearLayout card, String detail) {

        TextView textView = new TextView(this);

        textView.setText(detail);
        textView.setTextColor(Color.DKGRAY);
        textView.setTextSize(14);

        textView.setPadding(
                0, dp(8), 0, 0
        );

        card.addView(textView);
    }

    // Open registration page
    private void openRegistrationPage(String eventName) {

        Intent intent = new Intent(
                BrowseEventsActivity.this,
                EventRegistrationActivity.class
        );

        intent.putExtra("EVENT_NAME", eventName);

        startActivity(intent);
    }

    // Convert dp to pixels
    private int dp(int value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
