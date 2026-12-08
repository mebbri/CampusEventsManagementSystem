
package com.group7.campusevents;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MyProfileActivity extends AppCompatActivity {

    EditText etProfileName, etProfileEmail, etProfileStudentId;
    Button btnSaveProfile;

    SharedPreferences preferences;
    String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        etProfileName = findViewById(R.id.etProfileName);
        etProfileEmail = findViewById(R.id.etProfileEmail);
        etProfileStudentId = findViewById(R.id.etProfileStudentId);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        currentUserEmail = preferences.getString("currentUserEmail", "");

        if (currentUserEmail.isEmpty()) {
            Toast.makeText(this,
                    "Please log in again",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Create separate storage keys for each account
        String userKey = currentUserEmail.toLowerCase();

        String nameKey = "profileName_" + userKey;
        String emailKey = "profileEmail_" + userKey;
        String studentIdKey = "profileStudentId_" + userKey;

        // Load this user's profile
        etProfileName.setText(
                preferences.getString(nameKey, "")
        );

        etProfileEmail.setText(
                preferences.getString(emailKey, currentUserEmail)
        );

        etProfileStudentId.setText(
                preferences.getString(studentIdKey, "")
        );

        // Save this user's profile
        btnSaveProfile.setOnClickListener(v -> {

            String name = etProfileName.getText().toString().trim();
            String email = etProfileEmail.getText().toString().trim();
            String studentId = etProfileStudentId.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || studentId.isEmpty()) {

                Toast.makeText(this,
                        "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();

            } else {

                preferences.edit()
                        .putString(nameKey, name)
                        .putString(emailKey, email)
                        .putString(studentIdKey, studentId)
                        .apply();

                Toast.makeText(this,
                        "Profile saved successfully!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
