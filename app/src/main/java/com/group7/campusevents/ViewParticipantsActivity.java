
package com.group7.campusevents;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class ViewParticipantsActivity extends AppCompatActivity {

    TextView tvNoParticipants;
    ListView lvParticipants;

    SharedPreferences preferences;

    ArrayList<String> participantList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_participants);

        tvNoParticipants = findViewById(R.id.tvNoParticipants);
        lvParticipants = findViewById(R.id.lvParticipants);

        preferences = getSharedPreferences(
                "CampusEvents", MODE_PRIVATE
        );

        lvParticipants.setOnItemClickListener((parent, view, position, id) -> {
            showAttendanceOptions(position);
        });

        displayParticipants();
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayParticipants();
    }

    // Display all registered participants
    private void displayParticipants() {

        participantList.clear();

        try {
            JSONArray registrations = new JSONArray(
                    preferences.getString("registrations", "[]")
            );

            int presentCount = 0;
            int absentCount = 0;
            int unmarkedCount = 0;

            for (int i = 0; i < registrations.length(); i++) {

                JSONObject registration = registrations.getJSONObject(i);

                String eventName = registration.optString("eventName");
                String name = registration.optString("participantName");
                String studentId = registration.optString("studentId");
                String email = registration.optString("email");

                String attendance = registration.optString(
                        "attendanceStatus", "Not Marked"
                );

                if (attendance.equals("Present")) {
                    presentCount++;
                } else if (attendance.equals("Absent")) {
                    absentCount++;
                } else {
                    unmarkedCount++;
                }

                String details =
                        "Event: " + eventName + "\n" +
                                "Name: " + name + "\n" +
                                "Student ID: " + studentId + "\n" +
                                "Email: " + email + "\n" +
                                "Attendance: " + attendance + "\n" +
                                "Tap to update attendance";

                participantList.add(details);
            }

            if (participantList.isEmpty()) {

                tvNoParticipants.setText(
                        "No participants registered yet."
                );

                lvParticipants.setAdapter(null);

            } else {

                tvNoParticipants.setText(
                        "Total participants: " + participantList.size() +
                                "\nPresent: " + presentCount +
                                " | Absent: " + absentCount +
                                " | Not marked: " + unmarkedCount
                );

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        participantList
                );

                lvParticipants.setAdapter(adapter);
            }

        } catch (Exception e) {

            tvNoParticipants.setText(
                    "Unable to load participants."
            );

            lvParticipants.setAdapter(null);
        }
    }

    // Show attendance choices
    private void showAttendanceOptions(int position) {

        String[] options = {
                "Present",
                "Absent",
                "Not Marked"
        };

        new AlertDialog.Builder(this)
                .setTitle("Update Attendance")
                .setSingleChoiceItems(options, -1, (dialog, which) -> {

                    String selectedStatus = options[which];

                    dialog.dismiss();

                    updateAttendance(position, selectedStatus);
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }

    // Save attendance status
    private void updateAttendance(int position, String attendanceStatus) {

        try {

            JSONArray registrations = new JSONArray(
                    preferences.getString("registrations", "[]")
            );

            if (position < 0 || position >= registrations.length()) {
                return;
            }

            JSONObject registration =
                    registrations.getJSONObject(position);

            registration.put("attendanceStatus", attendanceStatus);

            preferences.edit()
                    .putString("registrations", registrations.toString())
                    .apply();

            Toast.makeText(
                    this,
                    "Attendance marked as " + attendanceStatus,
                    Toast.LENGTH_SHORT
            ).show();

            displayParticipants();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to update attendance.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
