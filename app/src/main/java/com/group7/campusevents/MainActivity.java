package com.group7.campusevents;

import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        TextView tvRegister = findViewById(R.id.tvRegister);

        // Open Registration page
        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    RegisterActivity.class
            );
            startActivity(intent);
        });

        // Login button
        btnLogin.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        "Please enter email and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences preferences =
                    getSharedPreferences("CampusEvents", MODE_PRIVATE);

            try {

                String savedAccounts =
                        preferences.getString("accounts", "[]");

                JSONArray accounts = new JSONArray(savedAccounts);

                boolean loginSuccessful = false;

                for (int i = 0; i < accounts.length(); i++) {

                    JSONObject account = accounts.getJSONObject(i);

                    String savedEmail = account.getString("email");
                    String savedPassword = account.getString("password");
                    String role = account.getString("role");

                    if (email.equalsIgnoreCase(savedEmail)
                            && password.equals(savedPassword)) {

                        // Save currently logged-in user's details
                        preferences.edit()
                                .putString("currentUserName",
                                        account.getString("name"))
                                .putString("currentUserEmail", savedEmail)
                                .putString("currentUserStudentId",
                                        account.getString("studentId"))
                                .putString("currentUserRole", role)
                                .apply();

                        Intent intent;

                        // Open dashboard according to user role
                        if (role.equals("Organizer")) {

                            intent = new Intent(this,
                                    OrganizerDashboardActivity.class);

                        } else if (role.equals("Administrator")) {

                            intent = new Intent(this,
                                    AdminDashboardActivity.class);

                        } else {

                            intent = new Intent(this,
                                    StudentDashboardActivity.class);
                        }

                        startActivity(intent);

                        loginSuccessful = true;
                        break;
                    }
                }

                if (!loginSuccessful) {
                    Toast.makeText(this,
                            "Invalid email or password",
                            Toast.LENGTH_SHORT).show();
                }

            } catch (Exception e) {

                Toast.makeText(this,
                        "Unable to log in. Please try again.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
