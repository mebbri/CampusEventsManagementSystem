
package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdminReportsActivity extends AppCompatActivity {

    TextView tvTotalEvents;
    TextView tvApprovedEvents;
    TextView tvPendingEvents;
    TextView tvRejectedEvents;
    TextView tvTotalRegistrations;
    TextView tvRegistrationsPerEvent;
    TextView tvUnavailableStatistics;

    TextView tvAttendanceStatistics;
    TextView tvFeedbackStatistics;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        tvTotalEvents = findViewById(R.id.tvTotalEvents);
        tvApprovedEvents = findViewById(R.id.tvApprovedEvents);
        tvPendingEvents = findViewById(R.id.tvPendingEvents);
        tvRejectedEvents = findViewById(R.id.tvRejectedEvents);
        tvTotalRegistrations = findViewById(R.id.tvTotalRegistrations);
        tvRegistrationsPerEvent = findViewById(R.id.tvRegistrationsPerEvent);
        tvUnavailableStatistics = findViewById(R.id.tvUnavailableStatistics);

        tvAttendanceStatistics = findViewById(R.id.tvAttendanceStatistics);
        tvFeedbackStatistics = findViewById(R.id.tvFeedbackStatistics);

        preferences = getSharedPreferences(
                "CampusEvents", MODE_PRIVATE
        );

        loadReports();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    private void loadReports() {

        try {

            JSONArray events = new JSONArray(
                    preferences.getString("events", "[]")
            );

            JSONArray registrations = new JSONArray(
                    preferences.getString("registrations", "[]")
            );

            JSONArray feedbackArray = new JSONArray(
                    preferences.getString("feedback", "[]")
            );

            // EVENT STATISTICS

            int approved = 0;
            int pending = 0;
            int rejected = 0;

            StringBuilder eventReport = new StringBuilder();

            for (int i = 0; i < events.length(); i++) {

                JSONObject event = events.getJSONObject(i);

                String title = event.optString(
                        "title", "Untitled Event"
                );

                String status = event.optString(
                        "status", "Pending"
                );

                if (status.equalsIgnoreCase("Approved")) {
                    approved++;
                } else if (status.equalsIgnoreCase("Rejected")) {
                    rejected++;
                } else {
                    pending++;
                }

                int registrationCount = 0;

                for (int j = 0; j < registrations.length(); j++) {

                    JSONObject registration =
                            registrations.getJSONObject(j);

                    if (registration.optString("eventName")
                            .equalsIgnoreCase(title)) {
                        registrationCount++;
                    }
                }

                eventReport.append(title)
                        .append(": ")
                        .append(registrationCount)
                        .append(" registration(s)\n\n");
            }

            tvTotalEvents.setText(
                    "Total Events: " + events.length()
            );

            tvApprovedEvents.setText(
                    "Approved Events: " + approved
            );

            tvPendingEvents.setText(
                    "Pending Events: " + pending
            );

            tvRejectedEvents.setText(
                    "Rejected Events: " + rejected
            );

            tvTotalRegistrations.setText(
                    "Total Registrations: " + registrations.length()
            );

            if (eventReport.length() == 0) {
                eventReport.append("No event data available.");
            }

            tvRegistrationsPerEvent.setText(
                    "Registrations Per Event\n\n" + eventReport
            );

            // ATTENDANCE STATISTICS

            int present = 0;
            int absent = 0;
            int notMarked = 0;

            for (int i = 0; i < registrations.length(); i++) {

                JSONObject registration =
                        registrations.getJSONObject(i);

                String attendance = registration.optString(
                        "attendanceStatus", "Not Marked"
                );

                if (attendance.equalsIgnoreCase("Present")) {
                    present++;
                } else if (attendance.equalsIgnoreCase("Absent")) {
                    absent++;
                } else {
                    notMarked++;
                }
            }

            int markedAttendance = present + absent;

            double attendanceRate = 0;

            if (markedAttendance > 0) {
                attendanceRate =
                        (present * 100.0) / markedAttendance;
            }

            tvAttendanceStatistics.setText(
                    "ATTENDANCE STATISTICS\n\n" +
                            "Present: " + present + "\n" +
                            "Absent: " + absent + "\n" +
                            "Not Marked: " + notMarked + "\n" +
                            "Attendance Rate: " +
                            String.format("%.1f", attendanceRate) + "%"
            );

            // FEEDBACK STATISTICS

            int totalFeedback = feedbackArray.length();
            double totalRating = 0;

            StringBuilder feedbackReport = new StringBuilder();

            for (int i = 0; i < feedbackArray.length(); i++) {

                JSONObject feedback =
                        feedbackArray.getJSONObject(i);

                totalRating += feedback.optDouble("rating", 0);
            }

            double averageRating = 0;

            if (totalFeedback > 0) {
                averageRating = totalRating / totalFeedback;
            }

            feedbackReport.append(
                    "Total Feedback: " + totalFeedback + "\n"
            );

            feedbackReport.append(
                    "Average Rating: " +
                            String.format("%.2f", averageRating) +
                            " / 5\n\n"
            );

            feedbackReport.append("FEEDBACK DETAILS\n\n");

            if (totalFeedback == 0) {

                feedbackReport.append(
                        "No feedback submissions available yet."
                );

            } else {

                for (int i = 0; i < feedbackArray.length(); i++) {

                    JSONObject feedback =
                            feedbackArray.getJSONObject(i);

                    String eventName = feedback.optString(
                            "eventName", "Unknown Event"
                    );

                    String studentName = feedback.optString(
                            "studentName", "Unknown Student"
                    );

                    double rating = feedback.optDouble(
                            "rating", 0
                    );

                    String comment = feedback.optString(
                            "comment", "No comment"
                    );

                    feedbackReport.append("Event: ")
                            .append(eventName)
                            .append("\nStudent: ")
                            .append(studentName)
                            .append("\nRating: ")
                            .append(rating)
                            .append(" / 5")
                            .append("\nComment: ")
                            .append(comment)
                            .append("\n\n--------------------\n\n");
                }
            }

            tvFeedbackStatistics.setText(
                    feedbackReport.toString()
            );

            tvUnavailableStatistics.setText(
                    "Attendance and feedback reports are now available."
            );

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to load reports.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
