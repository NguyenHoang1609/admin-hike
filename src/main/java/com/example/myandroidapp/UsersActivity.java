package com.example.myandroidapp;

import android.app.AlertDialog;
import android.os.Bundle;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UsersActivity extends AppCompatActivity {
    private final ApiClient api = new ApiClient();
    private final List<Map<String, Object>> items = new ArrayList<>();
    private SimpleAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Users");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setContentView(R.layout.activity_list);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleAdapter(items, this::titleFor);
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
        Object username = m.get("username");
        Object role = m.get("role");
        return (username != null ? username.toString() : "User") +
                (role != null ? (" • " + role) : "");
    }

    private void load() {
        new Thread(() -> {
            try {
                List<Map<String, Object>> data = api.listUsers();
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
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_user, null, false);
        EditText etUsername = view.findViewById(R.id.etUsername);
        EditText etRole = view.findViewById(R.id.etRole);

        if (initial != null) {
            if (initial.get("username") != null) etUsername.setText(initial.get("username").toString());
            if (initial.get("role") != null) etRole.setText(initial.get("role").toString());
        }

        new AlertDialog.Builder(this)
                .setTitle(initial == null ? "Create User" : "Edit User")
                .setView(view)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(initial == null ? "Create" : "Save", (d, w) -> {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("username", etUsername.getText().toString().trim());
                    payload.put("role", etRole.getText().toString().trim().isEmpty() ? "user" : etRole.getText().toString().trim());
                    if (initial == null) {
                        payload.put("password", "password");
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
                api.createUser(payload);
                runOnUiThread(this::load);
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void updateItem(int id, Map<String, Object> payload) {
        new Thread(() -> {
            try {
                api.updateUser(id, payload);
                runOnUiThread(this::load);
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void deleteItem(Map<String, Object> item) {
        int id = ((Number) item.get("id")).intValue();
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Delete this user? This cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> new Thread(() -> {
                    try {
                        api.deleteUser(id);
                        runOnUiThread(this::load);
                    } catch (IOException e) {
                        runOnUiThread(() -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                }).start())
                .show();
    }
}


