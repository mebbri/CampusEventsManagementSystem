
package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class ManageEventsActivity extends AppCompatActivity {

    ListView lvManageEvents;
    TextView tvNoEvents;

    ArrayList<String> eventList;
    ArrayAdapter<String> adapter;

    JSONArray events;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_events);

        lvManageEvents = findViewById(R.id.lvManageEvents);
        tvNoEvents = findViewById(R.id.tvNoEvents);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        eventList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                eventList
        );

        lvManageEvents.setAdapter(adapter);

        loadEvents();

        lvManageEvents.setOnItemClickListener((parent, view, position, id) -> {
            showDeleteDialog(position);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents();
    }

    private void loadEvents() {

        eventList.clear();

        try {
            String savedEvents = preferences.getString("events", "[]");
            events = new JSONArray(savedEvents);

            for (int i = 0; i < events.length(); i++) {

                JSONObject event = events.getJSONObject(i);

                String title = event.getString("title");
                String date = event.getString("date");
                String location = event.getString("location");

                eventList.add(
                        title + "\nDate: " + date
                                + "\nLocation: " + location
                                + "\n(Tap to delete)"
                );
            }

        } catch (Exception e) {
            Toast.makeText(this,
                    "Unable to load events",
                    Toast.LENGTH_SHORT).show();
        }

        adapter.notifyDataSetChanged();

        if (eventList.isEmpty()) {
            tvNoEvents.setVisibility(TextView.VISIBLE);
            lvManageEvents.setVisibility(ListView.GONE);
        } else {
            tvNoEvents.setVisibility(TextView.GONE);
            lvManageEvents.setVisibility(ListView.VISIBLE);
        }
    }

    private void showDeleteDialog(int position) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete this event?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    events.remove(position);

                    preferences.edit()
                            .putString("events", events.toString())
                            .apply();

                    Toast.makeText(this,
                            "Event deleted successfully",
                            Toast.LENGTH_SHORT).show();

                    loadEvents();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
