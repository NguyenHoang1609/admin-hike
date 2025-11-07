package com.example.myandroidapp.data;

import com.example.myandroidapp.BuildConfig;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import android.util.Log;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;

public class ApiClient {
    private final OkHttpClient client;
    private final Gson gson = new Gson();
    private final String base;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static final String TAG = "MyAndroidApp";
    
    public ApiClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor(message -> Log.d(TAG, message));
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        this.client = new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();
        this.base = BuildConfig.API_BASE_URL.replaceAll("/+\\$", "");
    }

    // Users
    public List<Map<String, Object>> listUsers() throws IOException {
        Request req = new Request.Builder().url(base + "/api/v1/users").build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 200);
            Type t = new TypeToken<List<Map<String, Object>>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public Map<String, Object> createUser(Map<String, Object> payload) throws IOException {
        RequestBody body = RequestBody.create(gson.toJson(payload), JSON);
        Request req = new Request.Builder()
                .url(base + "/api/v1/users")
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 201);
            Type t = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public Map<String, Object> updateUser(int id, Map<String, Object> payload) throws IOException {
        RequestBody body = RequestBody.create(gson.toJson(payload), JSON);
        Request req = new Request.Builder()
                .url(base + "/api/v1/users/" + id)
                .put(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 200);
            Type t = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public void deleteUser(int id) throws IOException {
        Request req = new Request.Builder()
                .url(base + "/api/v1/users/" + id)
                .delete()
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 204);
        }
    }

    // Hikes
    public List<Map<String, Object>> listHikes() throws IOException {
        Request req = new Request.Builder().url(base + "/api/v1/hikes").build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 200);
            Type t = new TypeToken<List<Map<String, Object>>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public Map<String, Object> createHike(Map<String, Object> payload) throws IOException {
        RequestBody body = RequestBody.create(gson.toJson(payload), JSON);
        Request req = new Request.Builder()
                .url(base + "/api/v1/hikes")
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 201);
            Type t = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public Map<String, Object> updateHike(int id, Map<String, Object> payload) throws IOException {
        RequestBody body = RequestBody.create(gson.toJson(payload), JSON);
        Request req = new Request.Builder()
                .url(base + "/api/v1/hikes/" + id)
                .put(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 200);
            Type t = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public void deleteHike(int id) throws IOException {
        Request req = new Request.Builder()
                .url(base + "/api/v1/hikes/" + id)
                .delete()
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 204);
        }
    }

    // Observations
    public List<Map<String, Object>> listObservations() throws IOException {
        Request req = new Request.Builder().url(base + "/api/v1/observations").build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 200);
            Type t = new TypeToken<List<Map<String, Object>>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public Map<String, Object> createObservation(Map<String, Object> payload) throws IOException {
        RequestBody body = RequestBody.create(gson.toJson(payload), JSON);
        Request req = new Request.Builder()
                .url(base + "/api/v1/observations")
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 201);
            Type t = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public Map<String, Object> updateObservation(int id, Map<String, Object> payload) throws IOException {
        RequestBody body = RequestBody.create(gson.toJson(payload), JSON);
        Request req = new Request.Builder()
                .url(base + "/api/v1/observations/" + id)
                .put(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 200);
            Type t = new TypeToken<Map<String, Object>>(){}.getType();
            return gson.fromJson(res.body().string(), t);
        }
    }
    public void deleteObservation(int id) throws IOException {
        Request req = new Request.Builder()
                .url(base + "/api/v1/observations/" + id)
                .delete()
                .build();
        try (Response res = client.newCall(req).execute()) {
            ensureOk(res, 204);
        }
    }

    private static void ensureOk(Response res, int expected) throws IOException {
        if (res.code() != expected) {
            String body = res.body() != null ? res.body().string() : "";
            throw new IOException("HTTP " + res.code() + ": " + body);
        }
    }
}


