package com.group7.campusevents;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventRegistrationActivity extends AppCompatActivity {

    private TextView tvSelectedEvent;
    private EditText etParticipantName, etParticipantId, etParticipantEmail;
    private Button btnConfirmRegistration;

    private SharedPreferences preferences;
    private String eventName;
    private String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_registration);

        tvSelectedEvent = findViewById(R.id.tvSelectedEvent);
        etParticipantName = findViewById(R.id.etParticipantName);
        etParticipantId = findViewById(R.id.etParticipantId);
        etParticipantEmail = findViewById(R.id.etParticipantEmail);
        btnConfirmRegistration = findViewById(R.id.btnConfirmRegistration);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        eventName = getIntent().getStringExtra("EVENT_NAME");

        if (eventName == null) {
            eventName = "";
        }

        tvSelectedEvent.setText(
                getString(R.string.selected_event_value, eventName)
        );

        currentUserEmail = preferences.getString("currentUserEmail", "");

        etParticipantName.setText(
                preferences.getString("currentUserName", "")
        );

        etParticipantId.setText(
                preferences.getString("currentUserStudentId", "")
        );

        etParticipantEmail.setText(currentUserEmail);

        btnConfirmRegistration.setOnClickListener(v -> registerForEvent());
    }

    private void registerForEvent() {

        String participantName =
                etParticipantName.getText().toString().trim();

        String studentId =
                etParticipantId.getText().toString().trim();

        String email =
                etParticipantEmail.getText().toString().trim();

        if (participantName.isEmpty()
                || studentId.isEmpty()
                || email.isEmpty()) {

            Toast.makeText(this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (eventName.isEmpty()) {
            Toast.makeText(this,
                    "Event not found",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserEmail.isEmpty()) {
            Toast.makeText(this,
                    "Please log in again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.equalsIgnoreCase(currentUserEmail)) {
            Toast.makeText(this,
                    "Please use your logged-in email address",
                    Toast.LENGTH_LONG).show();
            return;
        }

        try {

            JSONArray registrations = new JSONArray(
                    preferences.getString("registrations", "[]")
            );

            // Prevent duplicate registration
            for (int i = 0; i < registrations.length(); i++) {

                JSONObject registration = registrations.getJSONObject(i);

                String savedEvent = registration.optString("eventName");

                String savedEmail = registration.optString(
                        "registeredByEmail",
                        registration.optString("email")
                );

                if (savedEvent.equalsIgnoreCase(eventName)
                        && savedEmail.equalsIgnoreCase(currentUserEmail)) {

                    Toast.makeText(this,
                            "You have already registered for this event",
                            Toast.LENGTH_LONG).show();
                    return;
                }
            }

            // Save registration
            JSONObject newRegistration = new JSONObject();

            newRegistration.put("eventName", eventName);
            newRegistration.put("participantName", participantName);
            newRegistration.put("studentId", studentId);
            newRegistration.put("email", email);
            newRegistration.put("registeredByEmail", currentUserEmail);
            newRegistration.put("attendanceStatus", "Not Marked");

            registrations.put(newRegistration);

            // Create notification
            JSONArray notifications = new JSONArray(
                    preferences.getString("notifications", "[]")
            );

            JSONObject notification = new JSONObject();

            String currentDate = new SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
            ).format(new Date());

            notification.put("recipientEmail", currentUserEmail);
            notification.put("type", "Registration Confirmation");
            notification.put(
                    "message",
                    "Your registration for " + eventName + " was successful."
            );
            notification.put("date", currentDate);
            notification.put("timestamp", System.currentTimeMillis());

            notifications.put(notification);

            // Save both records
            boolean saved = preferences.edit()
                    .putString("registrations", registrations.toString())
                    .putString("notifications", notifications.toString())
                    .commit();

            if (!saved) {
                Toast.makeText(this,
                        "Could not save registration. Please try again.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            // Show success dialog
            new AlertDialog.Builder(this)
                    .setTitle("Registration Successful!")
                    .setMessage("You have successfully registered for "
                            + eventName + ".")
                    .setPositiveButton("OK", (dialog, which) -> finish())
                    .setCancelable(false)
                    .show();

        } catch (Exception e) {

            Toast.makeText(this,
                    "Registration failed: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}
