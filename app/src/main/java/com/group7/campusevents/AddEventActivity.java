package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class AddEventActivity extends AppCompatActivity {

    EditText etEventTitle, etEventDescription;
    EditText etEventDate, etEventLocation;
    EditText etMaxParticipants;

    Spinner spEventCategory;

    Button btnSaveEvent;

    SharedPreferences preferences;

    ArrayList<String> categories = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        preferences = getSharedPreferences(
                "CampusEvents", MODE_PRIVATE
        );

        etEventTitle = findViewById(R.id.etEventTitle);
        etEventDescription = findViewById(R.id.etEventDescription);
        etEventDate = findViewById(R.id.etEventDate);
        etEventLocation = findViewById(R.id.etEventLocation);
        etMaxParticipants = findViewById(R.id.etMaxParticipants);

        spEventCategory = findViewById(R.id.spEventCategory);

        btnSaveEvent = findViewById(R.id.btnSaveEvent);

        loadCategories();

        btnSaveEvent.setOnClickListener(v -> saveEvent());
    }

    // Load categories created by the Administrator
    private void loadCategories() {

        categories.clear();

        String savedCategories = preferences.getString(
                "eventCategories", ""
        );

        if (savedCategories.trim().isEmpty()) {

            categories.add("Academic Events");
            categories.add("Workshops");
            categories.add("Seminars");
            categories.add("Sports");
            categories.add("Cultural Events");
            categories.add("Competitions");
            categories.add("Social Events");

        } else {

            String[] categoryArray = savedCategories.split("\n");

            for (String category : categoryArray) {

                if (!category.trim().isEmpty()) {
                    categories.add(category.trim());
                }
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spEventCategory.setAdapter(adapter);
    }

    private void saveEvent() {

        String title = etEventTitle.getText().toString().trim();

        String description =
                etEventDescription.getText().toString().trim();

        String date = etEventDate.getText().toString().trim();

        String location =
                etEventLocation.getText().toString().trim();

        String maxParticipants =
                etMaxParticipants.getText().toString().trim();

        String category = "";

        if (spEventCategory.getSelectedItem() != null) {
            category = spEventCategory.getSelectedItem().toString();
        }

        // Validate fields
        if (title.isEmpty() || description.isEmpty()
                || date.isEmpty() || location.isEmpty()
                || maxParticipants.isEmpty() || category.isEmpty()) {

            Toast.makeText(this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        try {

            int maximum = Integer.parseInt(maxParticipants);

            if (maximum <= 0) {

                Toast.makeText(this,
                        "Maximum participants must be greater than zero",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            String savedEvents =
                    preferences.getString("events", "[]");

            JSONArray events = new JSONArray(savedEvents);

            JSONObject event = new JSONObject();

            event.put("title", title);
            event.put("description", description);
            event.put("category", category);
            event.put("date", date);
            event.put("location", location);
            event.put("maxParticipants", maximum);

            // New events must wait for Administrator approval
            event.put("status", "Pending");

            // Save organizer information
            String organizerEmail =
                    preferences.getString("currentUserEmail", "");

            event.put("organizerEmail", organizerEmail);

            events.put(event);

            preferences.edit()
                    .putString("events", events.toString())
                    .apply();

            Toast.makeText(this,
                    "Event submitted successfully! Waiting for administrator approval.",
                    Toast.LENGTH_LONG).show();

            finish();

        } catch (NumberFormatException e) {

            Toast.makeText(this,
                    "Please enter a valid participant number",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to submit event",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
