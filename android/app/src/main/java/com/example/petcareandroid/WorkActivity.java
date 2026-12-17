package com.example.petcareandroid;

import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.Reservation;
import com.google.gson.JsonObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class WorkActivity extends AppCompatActivity {
    private int reservationId;
    private EditText actionsField;
    private EditText distanceField;
    private CheckBox fedCheck;
    private EditText incidentField;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) uploadPhoto(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_work);
        reservationId = getIntent().getIntExtra("reservation_id", 0);
        actionsField = findViewById(R.id.actionsField);
        distanceField = findViewById(R.id.distanceField);
        fedCheck = findViewById(R.id.fedCheck);
        incidentField = findViewById(R.id.incidentField);
        loadReservation();
    }

    private void loadReservation() {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId, null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            Reservation reservation = Utils.getGson().fromJson(response, Reservation.class);
            actionsField.setText(reservation.getPerformedActions());
            fedCheck.setChecked(reservation.isFed());
            boolean walking = "WALKING".equals(reservation.getService().getServiceType());
            distanceField.setVisibility(walking ? View.VISIBLE : View.GONE);
            if (reservation.getDistanceKm() != null) distanceField.setText(String.valueOf(reservation.getDistanceKm()));
        });
    }

    private void showResult(String response) {
        Toast.makeText(this, Utils.isOk(response) ? R.string.saved : R.string.action_failed, Toast.LENGTH_SHORT).show();
    }

    private void showWorkResult(String response) {
        Toast.makeText(this, Utils.isOk(response) ? R.string.saved : R.string.work_not_in_progress, Toast.LENGTH_LONG).show();
    }

    public void startService(View view) {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/start", null, "PUT", this::showResult);
    }

    public void finishService(View view) {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/finish", null, "PUT", this::showResult);
    }

    public void saveWork(View view) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("performedActions", actionsField.getText().toString());
        jsonObject.addProperty("fed", String.valueOf(fedCheck.isChecked()));
        if (distanceField.getVisibility() == View.VISIBLE && !distanceField.getText().toString().isEmpty()) {
            jsonObject.addProperty("distanceKm", distanceField.getText().toString());
        }
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/work", jsonObject.toString(), "PUT", this::showWorkResult);
    }

    public void addPhoto(View view) {
        pickImage.launch("image/*");
    }

    private void uploadPhoto(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                bytes.write(buffer, 0, read);
            }
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("image", Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP));
            Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/photos", jsonObject.toString(), "POST", this::showWorkResult);
        } catch (IOException e) {
            Toast.makeText(this, R.string.action_failed, Toast.LENGTH_SHORT).show();
        }
    }

    public void registerIncident(View view) {
        if (incidentField.getText().toString().isEmpty()) return;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("incidentMessage", incidentField.getText().toString());
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/incidents", jsonObject.toString(), "POST", response -> {
            incidentField.setText("");
            showWorkResult(response);
        });
    }
}
