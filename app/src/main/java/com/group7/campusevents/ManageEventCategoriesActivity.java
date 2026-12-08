package com.group7.campusevents;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;

public class ManageEventCategoriesActivity extends AppCompatActivity {

    EditText etCategoryName;
    Button btnAddCategory;
    ListView lvCategories;

    SharedPreferences preferences;

    ArrayList<String> categories;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_event_categories);

        etCategoryName = findViewById(R.id.etCategoryName);
        btnAddCategory = findViewById(R.id.btnAddCategory);
        lvCategories = findViewById(R.id.lvCategories);

        preferences = getSharedPreferences("CampusEvents", MODE_PRIVATE);

        loadCategories();

        btnAddCategory.setOnClickListener(v -> addCategory());

        // Tap a category to update or delete it
        lvCategories.setOnItemClickListener((parent, view, position, id) -> {

            String category = categories.get(position);

            EditText input = new EditText(this);
            input.setText(category);
            input.setSingleLine(true);
            input.setSelection(input.getText().length());

            new AlertDialog.Builder(this)
                    .setTitle("Manage Category")
                    .setMessage("Update or delete this category.")
                    .setView(input)

                    .setPositiveButton("Update", (dialog, which) -> {

                        String newName = input.getText().toString().trim();

                        if (newName.isEmpty()) {
                            Toast.makeText(this,
                                    "Category name cannot be empty",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Prevent duplicate category names
                        for (int i = 0; i < categories.size(); i++) {

                            if (i != position &&
                                    categories.get(i).equalsIgnoreCase(newName)) {

                                Toast.makeText(this,
                                        "Category already exists",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }

                        categories.set(position, newName);

                        saveCategories();
                        refreshList();

                        Toast.makeText(this,
                                "Category updated successfully",
                                Toast.LENGTH_SHORT).show();
                    })

                    .setNeutralButton("Delete", (dialog, which) -> {

                        new AlertDialog.Builder(this)
                                .setTitle("Confirm Delete")
                                .setMessage("Delete " + category + "?")
                                .setPositiveButton("Yes", (d, w) ->
                                        deleteCategory(position))
                                .setNegativeButton("No", null)
                                .show();
                    })

                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // Load saved categories
    private void loadCategories() {

        String savedCategories =
                preferences.getString("eventCategories", null);

        if (savedCategories == null) {

            categories = new ArrayList<>(Arrays.asList(
                    "Academic Events",
                    "Workshops",
                    "Seminars",
                    "Sports",
                    "Cultural Events",
                    "Competitions",
                    "Social Events"
            ));

            saveCategories();

        } else {

            categories = new ArrayList<>(
                    Arrays.asList(savedCategories.split("\n"))
            );
        }

        refreshList();
    }

    // Add new category
    private void addCategory() {

        String category = etCategoryName.getText().toString().trim();

        if (category.isEmpty()) {
            etCategoryName.setError("Enter a category name");
            return;
        }

        for (String existing : categories) {

            if (existing.equalsIgnoreCase(category)) {

                Toast.makeText(this,
                        "Category already exists",
                        Toast.LENGTH_SHORT).show();
                return;
            }
        }

        categories.add(category);

        saveCategories();
        refreshList();

        etCategoryName.setText("");

        Toast.makeText(this,
                "Category added successfully",
                Toast.LENGTH_SHORT).show();
    }

    // Delete category
    private void deleteCategory(int position) {

        if (position < 0 || position >= categories.size()) {
            return;
        }

        categories.remove(position);

        saveCategories();
        refreshList();

        Toast.makeText(this,
                "Category deleted successfully",
                Toast.LENGTH_SHORT).show();
    }

    // Save categories permanently
    private void saveCategories() {

        String savedCategories = android.text.TextUtils.join(
                "\n", categories
        );

        preferences.edit()
                .putString("eventCategories", savedCategories)
                .apply();
    }

    // Refresh category list
    private void refreshList() {

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                categories
        );

        lvCategories.setAdapter(adapter);
    }
}
