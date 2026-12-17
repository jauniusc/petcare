package com.example.petcareandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.reflect.TypeToken;

import com.example.petcareandroid.model.Incident;
import com.example.petcareandroid.model.Reservation;
import com.example.petcareandroid.model.User;

public class ReservationActivity extends AppCompatActivity {
    private int reservationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);
        reservationId = getIntent().getIntExtra("reservation_id", 0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReservation();
    }

    private void loadReservation() {
        User user = new SessionManager(this).getCurrentUser();
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId, null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            Reservation r = Utils.getGson().fromJson(response, Reservation.class);
            TextView info = findViewById(R.id.reservationInfo);
            String text = r.getService().getTitle()
                    + "\n" + getString(R.string.res_status, r.getStatus())
                    + "\n" + getString(R.string.res_time, r.getStartTime(), r.getEndTime())
                    + "\n" + getString(R.string.res_pet, r.getPet())
                    + "\n" + getString(R.string.res_client, r.getClient())
                    + "\n" + getString(R.string.res_caregiver, r.getCaregiver())
                    + "\n" + getString(R.string.res_started, r.getActualStart())
                    + "\n" + getString(R.string.res_finished, r.getActualEnd())
                    + "\n" + getString(R.string.res_actions, r.getPerformedActions())
                    + "\n" + getString(R.string.res_distance, r.getDistanceKm())
                    + "\n" + getString(R.string.res_fed, getString(r.isFed() ? R.string.yes : R.string.no));
            info.setText(text);
            loadIncidents(info);
            boolean isEmployee = "Employee".equals(user.getRole());
            findViewById(R.id.workButton).setVisibility(isEmployee ? View.VISIBLE : View.GONE);
            findViewById(R.id.reviewButton).setVisibility("COMPLETED".equals(r.getStatus()) ? View.VISIBLE : View.GONE);
            boolean canCancel = "Client".equals(user.getRole())
                    && ("CREATED".equals(r.getStatus()) || "CONFIRMED".equals(r.getStatus()));
            findViewById(R.id.cancelButton).setVisibility(canCancel ? View.VISIBLE : View.GONE);
            boolean canConfirm = isEmployee && "CREATED".equals(r.getStatus());
            findViewById(R.id.confirmButton).setVisibility(canConfirm ? View.VISIBLE : View.GONE);
        });
    }

    private void loadIncidents(TextView info) {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/incidents", null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            List<Incident> incidents = Utils.getGson().fromJson(response, new TypeToken<List<Incident>>() {}.getType());
            StringBuilder text = new StringBuilder("\n").append(getString(R.string.incidents_title));
            if (incidents.isEmpty()) text.append(" ").append(getString(R.string.incidents_none));
            for (Incident incident : incidents) {
                text.append("\n- ").append(incident);
            }
            info.append(text);
        });
    }

    private void open(Class<?> activity) {
        Intent intent = new Intent(this, activity);
        intent.putExtra("reservation_id", reservationId);
        startActivity(intent);
    }

    public void openMessages(View view) {
        open(MessagesActivity.class);
    }

    public void openWork(View view) {
        open(WorkActivity.class);
    }

    public void openReview(View view) {
        open(ReviewActivity.class);
    }

    public void cancelReservation(View view) {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/cancel", null, "PUT", response -> {
            if (Utils.isOk(response)) {
                Toast.makeText(this, R.string.reservation_cancelled, Toast.LENGTH_SHORT).show();
                loadReservation();
            } else {
                Toast.makeText(this, R.string.action_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void confirmReservation(View view) {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/confirm", null, "PUT", response -> {
            if (Utils.isOk(response)) {
                Toast.makeText(this, R.string.reservation_confirmed, Toast.LENGTH_SHORT).show();
                loadReservation();
            } else {
                Toast.makeText(this, R.string.action_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
