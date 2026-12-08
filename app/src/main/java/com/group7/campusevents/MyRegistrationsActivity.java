
package com.group7.campusevents;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class MyRegistrationsActivity extends AppCompatActivity {

    TextView tvRegistrationStatus;
    TextView tvMyEventName;
    TextView tvMyParticipantName;
    TextView tvMyStudentId;
    TextView tvMyEmail;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_registrations);

        tvRegistrationStatus = findViewById(R.id.tvRegistrationStatus);
        tvMyEventName = findViewById(R.id.tvMyEventName);
        tvMyParticipantName = findViewById(R.id.tvMyParticipantName);
        tvMyStudentId = findViewById(R.id.tvMyStudentId);
        tvMyEmail = findViewById(R.id.tvMyEmail);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        displayRegistrations();
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayRegistrations();
    }

    private void displayRegistrations() {

        String currentUserEmail = preferences.getString(
                "currentUserEmail", ""
        );

        try {

            JSONArray registrations = new JSONArray(
                    preferences.getString("registrations", "[]")
            );

            StringBuilder eventList = new StringBuilder();
            StringBuilder nameList = new StringBuilder();
            StringBuilder studentIdList = new StringBuilder();
            StringBuilder emailList = new StringBuilder();

            int count = 0;

            for (int i = 0; i < registrations.length(); i++) {

                JSONObject registration = registrations.getJSONObject(i);

                String registeredBy = registration.optString(
                        "registeredByEmail",
                        registration.optString("email", "")
                );

                if (registeredBy.equalsIgnoreCase(currentUserEmail)) {

                    count++;

                    eventList.append("Registration ")
                            .append(count)
                            .append("\n")
                            .append("Event: ")
                            .append(registration.optString("eventName"))
                            .append("\n")
                            .append("Attendance: ")
                            .append(registration.optString(
                                    "attendanceStatus", "Not Marked"
                            ))
                            .append("\n\n");

                    nameList.append(registration.optString("participantName"))
                            .append("\n");

                    studentIdList.append(registration.optString("studentId"))
                            .append("\n");

                    emailList.append(registration.optString("email"))
                            .append("\n");
                }
            }

            if (count == 0) {

                tvRegistrationStatus.setText(
                        "You have not registered for any event yet."
                );

                tvMyEventName.setText("");
                tvMyParticipantName.setText("");
                tvMyStudentId.setText("");
                tvMyEmail.setText("");

            } else {

                tvRegistrationStatus.setText(
                        "You have " + count + " registration(s)."
                );

                tvMyEventName.setText(eventList.toString());
                tvMyParticipantName.setText(nameList.toString());
                tvMyStudentId.setText(studentIdList.toString());
                tvMyEmail.setText(emailList.toString());
            }

        } catch (Exception e) {

            tvRegistrationStatus.setText(
                    "Unable to load registrations: " + e.getMessage()
            );
        }
    }
}
