
package com.group7.campusevents;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import android.content.SharedPreferences;
import java.util.ArrayList;

public class ReviewEventSubmissionsActivity extends AppCompatActivity {

    ListView lvReviewEvents;
    TextView tvReviewInstructions;

    SharedPreferences preferences;
    JSONArray events;

    ArrayList<String> eventList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_event_submissions);

        lvReviewEvents = findViewById(R.id.lvReviewEvents);
        tvReviewInstructions = findViewById(R.id.tvReviewInstructions);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        lvReviewEvents.setOnItemClickListener((parent, view, position, id) ->
                showEventOptions(position));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {

        try {
            events = new JSONArray(
                    preferences.getString("events", "[]")
            );

            eventList = new ArrayList<>();

            for (int i = 0; i < events.length(); i++) {

                JSONObject event = events.getJSONObject(i);

                String title = event.optString("title", "Untitled Event");
                String date = event.optString("date", "No date");
                String status = event.optString("status", "Pending");

                eventList.add(
                        title + "\nDate: " + date + "\nStatus: " + status
                );
            }

            adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_list_item_1,
                    eventList
            );

            lvReviewEvents.setAdapter(adapter);

            if (eventList.isEmpty()) {
                tvReviewInstructions.setText(
                        "No event submissions are available."
                );
            } else {
                tvReviewInstructions.setText(
                        "Select an event to approve or reject it."
                );
            }

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to load events",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showEventOptions(int position) {

        JSONObject event = events.optJSONObject(position);

        if (event == null) return;

        String title = event.optString("title", "Event");
        String status = event.optString("status", "Pending");

        if (status.equals("Approved") || status.equals("Rejected")) {
            Toast.makeText(this,
                    "This event has already been reviewed.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String[] options = {"Approve Event", "Reject Event"};

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        updateEventStatus(position, "Approved");
                    } else {
                        updateEventStatus(position, "Rejected");
                    }

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateEventStatus(int position, String status) {

        try {
            JSONObject event = events.getJSONObject(position);
            event.put("status", status);

            preferences.edit()
                    .putString("events", events.toString())
                    .apply();

            Toast.makeText(this,
                    "Event " + status.toLowerCase() + " successfully",
                    Toast.LENGTH_SHORT).show();

            loadEvents();

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to update event status",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
