package com.example.myandroidapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myandroidapp.data.ApiClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HikesActivity extends AppCompatActivity {
    private static final String TAG = "MyAndroidApp";
    private final ApiClient api = new ApiClient();
    private final List<Map<String, Object>> items = new ArrayList<>();
    private SimpleAdapter adapter;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private final SimpleDateFormat displayDateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Hikes");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setContentView(R.layout.activity_list);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleAdapter(items, this::titleFor, this::bindDetails);
        recycler.setAdapter(adapter);

        adapter.setOnEditClick((pos) -> openDialog(items.get(pos)));
        adapter.setOnDeleteClick((pos) -> deleteItem(items.get(pos)));

        FloatingActionButton fab = findViewById(R.id.fabAdd);
        fab.setOnClickListener(v -> openDialog(null));

        load();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private String titleFor(Map<String, Object> m) {
        Object name = m.get("name");
        return name != null ? name.toString() : "Untitled Hike";
    }

    private void bindDetails(Map<String, Object> item, SimpleAdapter.VH holder) {
        StringBuilder subtitle = new StringBuilder();
        StringBuilder details = new StringBuilder();

        // Location
        Object location = item.get("location");
        if (location != null && !location.toString().trim().isEmpty()) {
            subtitle.append("📍 ").append(location.toString());
        }

        // Date
        Object date = item.get("date");
        if (date != null && !date.toString().trim().isEmpty()) {
            try {
                java.util.Date parsedDate = dateFormat.parse(date.toString());
                if (parsedDate != null) {
                    if (subtitle.length() > 0) subtitle.append(" • ");
                    subtitle.append("📅 ").append(displayDateFormat.format(parsedDate));
                } else {
                    if (subtitle.length() > 0) subtitle.append(" • ");
                    subtitle.append("📅 ").append(date.toString());
                }
            } catch (ParseException e) {
                if (subtitle.length() > 0) subtitle.append(" • ");
                subtitle.append("📅 ").append(date.toString());
            }
        }

        // Difficulty
        Object difficulty = item.get("difficulty");
        if (difficulty != null && !difficulty.toString().trim().isEmpty()) {
            details.append("Difficulty: ").append(difficulty.toString());
        }

        // Length
        Object length = item.get("lengthKm");
        if (length != null) {
            if (details.length() > 0) details.append(" • ");
            details.append("Length: ").append(length.toString()).append(" km");
        }

        // Parking
        Object parking = item.get("parkingAvailable");
        if (parking != null && !parking.toString().trim().isEmpty()) {
            if (details.length() > 0) details.append(" • ");
            details.append("Parking: ").append(parking.toString());
        }

        // Elevation
        Object elevation = item.get("elevationGainM");
        if (elevation != null) {
            if (details.length() > 0) details.append(" • ");
            details.append("Elevation: ").append(elevation.toString()).append(" m");
        }

        // Duration
        Object duration = item.get("averageDurationHr");
        if (duration != null) {
            if (details.length() > 0) details.append(" • ");
            details.append("Duration: ").append(duration.toString()).append(" hrs");
        }

        // Description
        Object description = item.get("description");
        if (description != null && !description.toString().trim().isEmpty()) {
            if (details.length() > 0) details.append("\n");
            String desc = description.toString();
            if (desc.length() > 100) {
                desc = desc.substring(0, 97) + "...";
            }
            details.append("Description: ").append(desc);
        }

        holder.tvSubtitle.setText(subtitle.toString());
        holder.tvSubtitle.setVisibility(subtitle.length() > 0 ? View.VISIBLE : View.GONE);
        holder.tvDetails.setText(details.toString());
        holder.tvDetails.setVisibility(details.length() > 0 ? View.VISIBLE : View.GONE);
    }

    private void load() {
        new Thread(() -> {
            try {
                Log.d(TAG, "Loading hikes from API...");
                List<Map<String, Object>> data = api.listHikes();
                Log.d(TAG, "Network response received. Count: " + data.size());
                Log.d(TAG, "Response data: " + data.toString());
                runOnUiThread(() -> {
                    items.clear();
                    items.addAll(data);
                    adapter.notifyDataSetChanged();
                    Log.d(TAG, "UI updated with " + items.size() + " items");
                });
            } catch (IOException e) {
                Log.e(TAG, "Network error loading hikes", e);
                Log.e(TAG, "Error message: " + e.getMessage());
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void openDialog(@Nullable Map<String, Object> initial) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_hike, null, false);
        EditText etName = view.findViewById(R.id.etName);
        EditText etLocation = view.findViewById(R.id.etLocation);
        EditText etDate = view.findViewById(R.id.etDate);
        EditText etDifficulty = view.findViewById(R.id.etDifficulty);
        EditText etLength = view.findViewById(R.id.etLength);
        EditText etParking = view.findViewById(R.id.etParking);
        EditText etElevation = view.findViewById(R.id.etElevation);
        EditText etDuration = view.findViewById(R.id.etDuration);
        EditText etDescription = view.findViewById(R.id.etDescription);

        // Setup date picker
        Calendar calendar = Calendar.getInstance();
        if (initial != null && initial.get("date") != null) {
            try {
                java.util.Date date = dateFormat.parse(initial.get("date").toString());
                if (date != null) {
                    calendar.setTime(date);
                    etDate.setText(displayDateFormat.format(date));
                } else {
                    etDate.setText(initial.get("date").toString());
                }
            } catch (ParseException e) {
                etDate.setText(initial.get("date").toString());
            }
        } else {
            etDate.setText(displayDateFormat.format(calendar.getTime()));
        }

        if (initial != null) {
            if (initial.get("name") != null) etName.setText(initial.get("name").toString());
            if (initial.get("location") != null) etLocation.setText(initial.get("location").toString());
            if (initial.get("difficulty") != null) etDifficulty.setText(initial.get("difficulty").toString());
            if (initial.get("lengthKm") != null) etLength.setText(initial.get("lengthKm").toString());
            if (initial.get("parkingAvailable") != null) etParking.setText(initial.get("parkingAvailable").toString());
            if (initial.get("elevationGainM") != null) etElevation.setText(initial.get("elevationGainM").toString());
            if (initial.get("averageDurationHr") != null) etDuration.setText(initial.get("averageDurationHr").toString());
            if (initial.get("description") != null) etDescription.setText(initial.get("description").toString());
        }

        // Setup difficulty dropdown
        etDifficulty.setOnClickListener(v -> {
            String[] options = {"Easy", "Moderate", "Hard", "Very Hard"};
            int selectedIndex = -1;
            String currentValue = etDifficulty.getText().toString();
            for (int i = 0; i < options.length; i++) {
                if (options[i].equals(currentValue)) {
                    selectedIndex = i;
                    break;
                }
            }
            new AlertDialog.Builder(this)
                    .setTitle("Select Difficulty")
                    .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                        etDifficulty.setText(options[which]);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Setup parking dropdown
        etParking.setOnClickListener(v -> {
            String[] options = {"Yes", "No", "Limited"};
            int selectedIndex = -1;
            String currentValue = etParking.getText().toString();
            for (int i = 0; i < options.length; i++) {
                if (options[i].equals(currentValue)) {
                    selectedIndex = i;
                    break;
                }
            }
            new AlertDialog.Builder(this)
                    .setTitle("Select Parking Available")
                    .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                        etParking.setText(options[which]);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Date picker click listener
        etDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(this, (view1, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                etDate.setText(displayDateFormat.format(calendar.getTime()));
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        new AlertDialog.Builder(this)
                .setTitle(initial == null ? "Create Hike" : "Edit Hike")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(initial == null ? "Create" : "Save", (d, w) -> {
                    // Validate required fields
                    String name = etName.getText().toString().trim();
                    String location = etLocation.getText().toString().trim();
                    String dateStr = etDate.getText().toString().trim();
                    String difficulty = etDifficulty.getText().toString().trim();
                    String lengthStr = etLength.getText().toString().trim();
                    String parking = etParking.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (location.isEmpty()) {
                        Toast.makeText(this, "Location is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (dateStr.isEmpty()) {
                        Toast.makeText(this, "Date is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (difficulty.isEmpty()) {
                        Toast.makeText(this, "Difficulty is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (lengthStr.isEmpty()) {
                        Toast.makeText(this, "Length is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (parking.isEmpty()) {
                        Toast.makeText(this, "Parking Available is required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> payload = new HashMap<>();
                    payload.put("name", name);
                    payload.put("location", location);
                    
                    // Convert display date format back to API format
                    try {
                        java.util.Date date = displayDateFormat.parse(dateStr);
                        if (date != null) {
                            payload.put("date", dateFormat.format(date));
                        } else {
                            payload.put("date", dateStr);
                        }
                    } catch (ParseException e) {
                        payload.put("date", dateStr);
                    }
                    
                    payload.put("difficulty", difficulty);
                    try {
                        payload.put("lengthKm", Double.parseDouble(lengthStr));
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid length value", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    payload.put("parkingAvailable", parking);
                    
                    String elevationStr = etElevation.getText().toString().trim();
                    if (!elevationStr.isEmpty()) {
                        try {
                            payload.put("elevationGainM", Double.parseDouble(elevationStr));
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Invalid elevation value", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    
                    String durationStr = etDuration.getText().toString().trim();
                    if (!durationStr.isEmpty()) {
                        try {
                            payload.put("averageDurationHr", Double.parseDouble(durationStr));
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Invalid duration value", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    
                    if (!etDescription.getText().toString().trim().isEmpty())
                        payload.put("description", etDescription.getText().toString().trim());

                    if (initial == null) {
                        createItem(payload);
                    } else {
                        int id = ((Number) initial.get("id")).intValue();
                        updateItem(id, payload);
                    }
                })
                .show();
    }

    private void createItem(Map<String, Object> payload) {
        new Thread(() -> {
            try {
                Log.d(TAG, "Creating hike with payload: " + payload.toString());
                Map<String, Object> response = api.createHike(payload);
                Log.d(TAG, "Create hike response: " + response.toString());
                runOnUiThread(this::load);
            } catch (IOException e) {
                Log.e(TAG, "Network error creating hike", e);
                Log.e(TAG, "Error message: " + e.getMessage());
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void updateItem(int id, Map<String, Object> payload) {
        new Thread(() -> {
            try {
                Log.d(TAG, "Updating hike ID: " + id + " with payload: " + payload.toString());
                Map<String, Object> response = api.updateHike(id, payload);
                Log.d(TAG, "Update hike response: " + response.toString());
                runOnUiThread(this::load);
            } catch (IOException e) {
                Log.e(TAG, "Network error updating hike", e);
                Log.e(TAG, "Error message: " + e.getMessage());
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void deleteItem(Map<String, Object> item) {
        int id = ((Number) item.get("id")).intValue();
        new AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Delete this hike? This cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> new Thread(() -> {
                    try {
                        Log.d(TAG, "Deleting hike ID: " + id);
                        api.deleteHike(id);
                        Log.d(TAG, "Hike deleted successfully");
                        runOnUiThread(this::load);
                    } catch (IOException e) {
                        Log.e(TAG, "Network error deleting hike", e);
                        Log.e(TAG, "Error message: " + e.getMessage());
                        runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }).start())
                .show();
    }
}


