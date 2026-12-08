
package com.group7.campusevents;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    EditText etFullName, etRegEmail, etStudentId;
    EditText etRegPassword, etConfirmPassword, etOrganizerCode;

    Spinner spRole;

    Button btnRegister;
    TextView tvLogin;

    ImageButton btnTogglePassword;
    ImageButton btnToggleConfirmPassword;

    private boolean passwordVisible = false;
    private boolean confirmPasswordVisible = false;

    private static final String ORGANIZER_CODE = "CAMPUS-ORG-2026";
    private static final String ADMIN_CODE = "CAMPUS-ADMIN-2026";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Connect XML fields
        etFullName = findViewById(R.id.etFullName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etStudentId = findViewById(R.id.etStudentId);

        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etOrganizerCode = findViewById(R.id.etOrganizerCode);

        spRole = findViewById(R.id.spRole);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);

        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirmPassword =
                findViewById(R.id.btnToggleConfirmPassword);

        // Set user roles
        String[] roles = {"Student", "Organizer", "Administrator"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roles
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spRole.setAdapter(adapter);

        // Show authorization code for Organizer and Administrator
        spRole.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (position == 1 || position == 2) {
                            etOrganizerCode.setVisibility(View.VISIBLE);

                            if (position == 1) {
                                etOrganizerCode.setHint(
                                        "Organizer Authorization Code"
                                );
                            } else {
                                etOrganizerCode.setHint(
                                        "Administrator Authorization Code"
                                );
                            }

                        } else {
                            etOrganizerCode.setVisibility(View.GONE);
                            etOrganizerCode.setText("");
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {

                        etOrganizerCode.setVisibility(View.GONE);
                    }
                });

        // Show or hide password
        btnTogglePassword.setOnClickListener(v -> {

            if (passwordVisible) {

                etRegPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance()
                );

                btnTogglePassword.setImageResource(R.drawable.ic_eye);
                btnTogglePassword.setContentDescription("Show password");

                passwordVisible = false;

            } else {

                etRegPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance()
                );

                btnTogglePassword.setImageResource(R.drawable.ic_eye_off);
                btnTogglePassword.setContentDescription("Hide password");

                passwordVisible = true;
            }

            etRegPassword.setSelection(
                    etRegPassword.getText().length()
            );
        });

        // Show or hide confirmation password
        btnToggleConfirmPassword.setOnClickListener(v -> {

            if (confirmPasswordVisible) {

                etConfirmPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance()
                );

                btnToggleConfirmPassword.setImageResource(
                        R.drawable.ic_eye
                );

                btnToggleConfirmPassword.setContentDescription(
                        "Show confirmation password"
                );

                confirmPasswordVisible = false;

            } else {

                etConfirmPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance()
                );

                btnToggleConfirmPassword.setImageResource(
                        R.drawable.ic_eye_off
                );

                btnToggleConfirmPassword.setContentDescription(
                        "Hide confirmation password"
                );

                confirmPasswordVisible = true;
            }

            etConfirmPassword.setSelection(
                    etConfirmPassword.getText().length()
            );
        });

        // Register button
        btnRegister.setOnClickListener(v -> registerUser());

        // Back to log in
        tvLogin.setOnClickListener(v -> {

            startActivity(new Intent(
                    RegisterActivity.this,
                    MainActivity.class
            ));

            finish();
        });
    }

    private void registerUser() {

        String name = etFullName.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();

        String password = etRegPassword.getText().toString();

        String confirmPassword =
                etConfirmPassword.getText().toString();

        String role = spRole.getSelectedItem().toString();

        String organizerCode =
                etOrganizerCode.getText().toString().trim();

        // Check empty fields
        if (name.isEmpty() || email.isEmpty()
                || studentId.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate email
        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {

            Toast.makeText(this,
                    "Please enter a valid email address",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate password length
        if (password.length() < 6) {

            Toast.makeText(this,
                    "Password must contain at least 6 characters",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {

            Toast.makeText(this,
                    "Passwords do not match",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Check role authorization
        if (role.equals("Organizer")
                && !ORGANIZER_CODE.equals(organizerCode)) {

            Toast.makeText(this,
                    "Invalid Organizer Authorization Code",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (role.equals("Administrator")
                && !ADMIN_CODE.equals(organizerCode)) {

            Toast.makeText(this,
                    "Invalid Administrator Authorization Code",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // SharedPreferences
        SharedPreferences prefs =
                getSharedPreferences("CampusEvents", MODE_PRIVATE);

        try {

            JSONArray accounts = new JSONArray(
                    prefs.getString("accounts", "[]")
            );

            // Check duplicate email
            for (int i = 0; i < accounts.length(); i++) {

                JSONObject existing = accounts.getJSONObject(i);

                if (existing.optString("email")
                        .equalsIgnoreCase(email)) {

                    Toast.makeText(this,
                            "This email is already registered",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Create new account
            JSONObject account = new JSONObject();

            account.put("name", name);
            account.put("email", email);
            account.put("studentId", studentId);
            account.put("password", password);
            account.put("role", role);

            accounts.put(account);

            // Save accounts
            boolean saved = prefs.edit()
                    .putString("accounts", accounts.toString())
                    .commit();

            if (!saved) {
                Toast.makeText(this,
                        "Unable to save account. Please try again.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(this,
                    role + " account created successfully!",
                    Toast.LENGTH_LONG).show();

            // Return to log in
            Intent intent = new Intent(
                    RegisterActivity.this,
                    MainActivity.class
            );

            startActivity(intent);
            finish();

        } catch (Exception e) {

            Toast.makeText(this,
                    "Registration failed. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}