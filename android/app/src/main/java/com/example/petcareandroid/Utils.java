package com.example.petcareandroid;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class Utils {
    public static final String HOME_URL = "http://10.0.2.2:8080";

    public interface ResponseCallback {
        void onResponse(String response);
    }

    public static String sendRequest(String requestUrl, String requestBody, String requestMethod, String token) throws IOException {
        URL url = new URL(requestUrl);
        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
        httpURLConnection.setRequestMethod(requestMethod);
        httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        httpURLConnection.setRequestProperty("Accept", "application/json");
        if (token != null) {
            httpURLConnection.setRequestProperty("Authorization", token);
        }
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setConnectTimeout(15000);

        if (requestBody != null) {
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            OutputStream outputStream = httpURLConnection.getOutputStream();
            BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));
            bufferedWriter.write(requestBody);
            bufferedWriter.close();
            outputStream.close();
        }

        int code = httpURLConnection.getResponseCode();
        if (code == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream(), "UTF-8"));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            return response.toString();
        } else {
            return "Error";
        }
    }

    public static void runRequest(Context context, String url, String body, String method, ResponseCallback callback) {
        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());
        String token = new SessionManager(context).getToken();
        executor.execute(() -> {
            try {
                String response = sendRequest(url, body, method, token);
                handler.post(() -> callback.onResponse(response));
            } catch (IOException e) {
                handler.post(() -> Toast.makeText(context, R.string.connection_failed, Toast.LENGTH_SHORT).show());
            }
        });
    }

    public static boolean isOk(String response) {
        return response != null && !response.isEmpty() && !response.equals("Error") && !response.equals("null");
    }

    public static Gson getGson() {
        return new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
                .create();
    }
}
