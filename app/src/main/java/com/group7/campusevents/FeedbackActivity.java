
package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class FeedbackActivity extends AppCompatActivity {

    Spinner spFeedbackEvent;
    RatingBar ratingEvent;
    EditText etFeedbackComment;
    Button btnSubmitFeedback;
    TextView tvFeedbackStatus;

    SharedPreferences preferences;

    ArrayList<String> attendedEvents = new ArrayList<>();

    String currentUserEmail;
    String currentUserName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        spFeedbackEvent = findViewById(R.id.spFeedbackEvent);
        ratingEvent = findViewById(R.id.ratingEvent);
        etFeedbackComment = findViewById(R.id.etFeedbackComment);
        btnSubmitFeedback = findViewById(R.id.btnSubmitFeedback);
        tvFeedbackStatus = findViewById(R.id.tvFeedbackStatus);

        preferences = getSharedPreferences(
                "CampusEvents", MODE_PRIVATE
        );

        currentUserEmail = preferences.getString(
                "currentUserEmail", ""
        );

        currentUserName = preferences.getString(
                "currentUserName", "Student"
        );

        loadAttendedEvents();

        btnSubmitFeedback.setOnClickListener(v -> submitFeedback());
    }

    private void loadAttendedEvents() {

        attendedEvents.clear();

        try {

            JSONArray registrations = new JSONArray(
                    preferences.getString("registrations", "[]")
            );

            for (int i = 0; i < registrations.length(); i++) {

                JSONObject registration =
                        registrations.getJSONObject(i);

                String registeredEmail = registration.optString(
                        "registeredByEmail",
                        registration.optString("email", "")
                );

                String attendance = registration.optString(
                        "attendanceStatus", "Not Marked"
                );

                String eventName = registration.optString(
                        "eventName", ""
                );

                if (registeredEmail.equalsIgnoreCase(currentUserEmail)
                        && attendance.equalsIgnoreCase("Present")
                        && !eventName.isEmpty()
                        && !attendedEvents.contains(eventName)) {

                    attendedEvents.add(eventName);
                }
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    attendedEvents
            );

            adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
            );

            spFeedbackEvent.setAdapter(adapter);

            if (attendedEvents.isEmpty()) {

                tvFeedbackStatus.setText(
                        "You have no attended events available for feedback yet."
                );

                btnSubmitFeedback.setEnabled(false);

            } else {

                tvFeedbackStatus.setText(
                        "You can submit feedback for your attended events."
                );

                btnSubmitFeedback.setEnabled(true);
            }

        } catch (Exception e) {

            tvFeedbackStatus.setText(
                    "Unable to load attended events."
            );

            btnSubmitFeedback.setEnabled(false);
        }
    }

    private void submitFeedback() {

        if (attendedEvents.isEmpty()) {
            Toast.makeText(
                    this,
                    "No attended events available.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String eventName = spFeedbackEvent.getSelectedItem().toString();

        String comment = etFeedbackComment.getText()
                .toString().trim();

        float rating = ratingEvent.getRating();

        if (comment.isEmpty()) {

            etFeedbackComment.setError(
                    "Please write your feedback"
            );

            etFeedbackComment.requestFocus();
            return;
        }

        try {

            JSONArray feedbackArray = new JSONArray(
                    preferences.getString("feedback", "[]")
            );

            JSONObject feedback = null;

            // Update existing feedback instead of creating duplicates
            for (int i = 0; i < feedbackArray.length(); i++) {

                JSONObject existing =
                        feedbackArray.getJSONObject(i);

                if (existing.optString("eventName")
                        .equalsIgnoreCase(eventName)
                        && existing.optString("studentEmail")
                        .equalsIgnoreCase(currentUserEmail)) {

                    feedback = existing;
                    break;
                }
            }

            if (feedback == null) {
                feedback = new JSONObject();
                feedbackArray.put(feedback);
            }

            feedback.put("eventName", eventName);
            feedback.put("studentEmail", currentUserEmail);
            feedback.put("studentName", currentUserName);
            feedback.put("rating", rating);
            feedback.put("comment", comment);
            feedback.put("timestamp", System.currentTimeMillis());

            preferences.edit()
                    .putString("feedback", feedbackArray.toString())
                    .apply();

            Toast.makeText(
                    this,
                    "Feedback submitted successfully!",
                    Toast.LENGTH_LONG
            ).show();

            etFeedbackComment.setText("");
            ratingEvent.setRating(5);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to submit feedback.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
