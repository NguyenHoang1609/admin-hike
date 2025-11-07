package com.example.myandroidapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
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

public class ObservationsActivity extends AppCompatActivity {
    private final ApiClient api = new ApiClient();
    private final List<Map<String, Object>> items = new ArrayList<>();
    private final List<Map<String, Object>> hikes = new ArrayList<>();
    private SimpleAdapter adapter;
    private final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Observations");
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

        loadHikes();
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
        Object text = m.get("observationText");
        return text != null ? text.toString() : "Observation";
    }

    private void bindDetails(Map<String, Object> item, SimpleAdapter.VH holder) {
        StringBuilder subtitle = new StringBuilder();
        StringBuilder details = new StringBuilder();

        // Get hike name
        Object hikeId = item.get("hikeId");
        if (hikeId != null) {
            String hikeName = findHikeName(((Number) hikeId).intValue());
            if (!hikeName.isEmpty()) {
                subtitle.append("🏔️ Hike: ").append(hikeName);
            }
        }

        // Get time observed
        Object timeObserved = item.get("timeObserved");
        if (timeObserved != null) {
            try {
                java.util.Date date = dateTimeFormat.parse(timeObserved.toString());
                if (date != null) {
                    if (subtitle.length() > 0) subtitle.append(" • ");
                    subtitle.append("🕐 ").append(displayFormat.format(date));
                }
            } catch (ParseException e) {
                if (subtitle.length() > 0) subtitle.append(" • ");
                subtitle.append("🕐 ").append(timeObserved.toString());
            }
        }

        // Get comments
        Object comments = item.get("comments");
        if (comments != null && !comments.toString().trim().isEmpty()) {
            String commentText = comments.toString();
            if (commentText.length() > 150) {
                commentText = commentText.substring(0, 147) + "...";
            }
            details.append("💬 Comments: ").append(commentText);
        }

        holder.tvSubtitle.setText(subtitle.toString());
        holder.tvSubtitle.setVisibility(subtitle.length() > 0 ? View.VISIBLE : View.GONE);
        holder.tvDetails.setText(details.toString());
        holder.tvDetails.setVisibility(details.length() > 0 ? View.VISIBLE : View.GONE);
    }

    private String findHikeName(int hikeId) {
        for (Map<String, Object> hike : hikes) {
            Object id = hike.get("id");
            if (id != null && ((Number) id).intValue() == hikeId) {
                Object name = hike.get("name");
                return name != null ? name.toString() : "";
            }
        }
        return "";
    }

    private void loadHikes() {
        new Thread(() -> {
            try {
                List<Map<String, Object>> data = api.listHikes();
                runOnUiThread(() -> {
                    hikes.clear();
                    hikes.addAll(data);
                });
            } catch (IOException e) {
                // Silently fail - hikes will just be empty
            }
        }).start();
    }

    private void load() {
        new Thread(() -> {
            try {
                List<Map<String, Object>> data = api.listObservations();
                runOnUiThread(() -> {
                    items.clear();
                    items.addAll(data);
                    adapter.notifyDataSetChanged();
                });
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void openDialog(@Nullable Map<String, Object> initial) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_observation, null, false);
        Spinner spinnerHike = view.findViewById(R.id.spinnerHike);
        EditText etText = view.findViewById(R.id.etObservationText);
        EditText etObservedAt = view.findViewById(R.id.etObservedAt);
        EditText etComments = view.findViewById(R.id.etComments);

        // Setup hike spinner
        List<String> hikeNames = new ArrayList<>();
        List<Integer> hikeIds = new ArrayList<>();
        hikeNames.add("Select a hike");
        hikeIds.add(-1);
        for (Map<String, Object> hike : hikes) {
            Object name = hike.get("name");
            Object id = hike.get("id");
            if (name != null && id != null) {
                hikeNames.add(name.toString());
                hikeIds.add(((Number) id).intValue());
            }
        }
        ArrayAdapter<String> hikeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, hikeNames);
        hikeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHike.setAdapter(hikeAdapter);

        // Set initial values
        int selectedHikeIndex = 0;
        if (initial != null) {
            if (initial.get("observationText") != null) etText.setText(initial.get("observationText").toString());
            if (initial.get("comments") != null) etComments.setText(initial.get("comments").toString());
            
            Object hikeId = initial.get("hikeId");
            if (hikeId != null) {
                int id = ((Number) hikeId).intValue();
                for (int i = 0; i < hikeIds.size(); i++) {
                    if (hikeIds.get(i) == id) {
                        selectedHikeIndex = i;
                        break;
                    }
                }
            }
            
            Object timeObserved = initial.get("timeObserved");
            if (timeObserved != null) {
                try {
                    java.util.Date date = dateTimeFormat.parse(timeObserved.toString());
                    if (date != null) {
                        etObservedAt.setText(displayFormat.format(date));
                    } else {
                        etObservedAt.setText(timeObserved.toString());
                    }
                } catch (ParseException e) {
                    etObservedAt.setText(timeObserved.toString());
                }
            }
        }
        spinnerHike.setSelection(selectedHikeIndex);

        // Setup date/time picker
        Calendar calendar = Calendar.getInstance();
        if (initial != null && initial.get("timeObserved") != null) {
            try {
                java.util.Date date = dateTimeFormat.parse(initial.get("timeObserved").toString());
                if (date != null) {
                    calendar.setTime(date);
                }
            } catch (ParseException ignored) {}
        }

        etObservedAt.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(this, (view1, year, month, dayOfMonth) -> {
                calendar.set(year, month, dayOfMonth);
                TimePickerDialog timePicker = new TimePickerDialog(this, (view2, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    etObservedAt.setText(displayFormat.format(calendar.getTime()));
                }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
                timePicker.show();
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        new AlertDialog.Builder(this)
                .setTitle(initial == null ? "Create Observation" : "Edit Observation")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(initial == null ? "Create" : "Save", (d, w) -> {
                    Map<String, Object> payload = new HashMap<>();
                    int selectedIndex = spinnerHike.getSelectedItemPosition();
                    if (selectedIndex > 0 && selectedIndex < hikeIds.size()) {
                        payload.put("hikeId", hikeIds.get(selectedIndex));
                    }
                    payload.put("observationText", etText.getText().toString().trim());
                    
                    String dateTimeStr = etObservedAt.getText().toString().trim();
                    if (!dateTimeStr.isEmpty()) {
                        try {
                            java.util.Date date = displayFormat.parse(dateTimeStr);
                            if (date != null) {
                                payload.put("timeObserved", dateTimeFormat.format(date));
                            } else {
                                payload.put("timeObserved", dateTimeStr);
                            }
                        } catch (ParseException e) {
                            payload.put("timeObserved", dateTimeStr);
                        }
                    }
                    
                    if (!etComments.getText().toString().trim().isEmpty())
                        payload.put("comments", etComments.getText().toString().trim());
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
                api.createObservation(payload);
                runOnUiThread(this::load);
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void updateItem(int id, Map<String, Object> payload) {
        new Thread(() -> {
            try {
                api.updateObservation(id, payload);
                runOnUiThread(this::load);
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void deleteItem(Map<String, Object> item) {
        int id = ((Number) item.get("id")).intValue();
        new AlertDialog.Builder(this)
                .setTitle("Delete Observation")
                .setMessage("Delete this observation? This cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> new Thread(() -> {
                    try {
                        api.deleteObservation(id);
                        runOnUiThread(this::load);
                    } catch (IOException e) {
                        runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }).start())
                .show();
    }
}


