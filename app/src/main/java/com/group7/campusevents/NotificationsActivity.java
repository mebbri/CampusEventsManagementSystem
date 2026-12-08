package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class NotificationsActivity extends AppCompatActivity {

    private TextView tvNoNotifications;
    private ListView lvNotifications;

    private SharedPreferences preferences;
    private ArrayList<String> notificationList;
    private ArrayList<String> notificationDetails;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        tvNoNotifications = findViewById(R.id.tvNoNotifications);
        lvNotifications = findViewById(R.id.lvNotifications);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        notificationList = new ArrayList<>();
        notificationDetails = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                notificationList
        );

        lvNotifications.setAdapter(adapter);

        lvNotifications.setOnItemClickListener((parent, view, position, id) -> {

            String details = notificationDetails.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("Notification Details")
                    .setMessage(details)
                    .setPositiveButton("OK", null)
                    .show();
        });

        loadNotifications();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (preferences != null && adapter != null) {
            loadNotifications();
        }
    }

    private void loadNotifications() {

        notificationList.clear();
        notificationDetails.clear();

        String currentUserEmail = preferences.getString(
                "currentUserEmail", ""
        );

        try {

            JSONArray notifications = new JSONArray(
                    preferences.getString("notifications", "[]")
            );

            for (int i = notifications.length() - 1; i >= 0; i--) {

                JSONObject notification = notifications.getJSONObject(i);

                String recipientEmail = notification.optString(
                        "recipientEmail", ""
                );

                if (recipientEmail.equalsIgnoreCase(currentUserEmail)
                        || recipientEmail.equalsIgnoreCase("ALL")) {

                    String message = notification.optString(
                            "message", "New notification"
                    );

                    String date = notification.optString("date", "");

                    String displayMessage = message;

                    if (!date.isEmpty()) {
                        displayMessage += "\nDate: " + date;
                    }

                    notificationList.add(displayMessage);
                    notificationDetails.add(displayMessage);
                }
            }

        } catch (Exception e) {

            ToastMessage("Could not load notifications: " + e.getMessage());
        }

        adapter.notifyDataSetChanged();

        if (notificationList.isEmpty()) {

            tvNoNotifications.setVisibility(View.VISIBLE);
            lvNotifications.setVisibility(View.GONE);

        } else {

            tvNoNotifications.setVisibility(View.GONE);
            lvNotifications.setVisibility(View.VISIBLE);
        }
    }

    private void ToastMessage(String message) {
        android.widget.Toast.makeText(
                this,
                message,
                android.widget.Toast.LENGTH_LONG
        ).show();
    }
}
