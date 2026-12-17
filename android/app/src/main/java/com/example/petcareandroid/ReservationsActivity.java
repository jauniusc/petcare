package com.example.petcareandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.Reservation;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ReservationsActivity extends AppCompatActivity {
    private final List<Reservation> reservations = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservations);
        ListView reservationsList = findViewById(R.id.reservationsList);
        reservationsList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ReservationsActivity.this, ReservationActivity.class);
            intent.putExtra("reservation_id", reservations.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/my", null, "GET", response -> {
            reservations.clear();
            if (Utils.isOk(response)) {
                Type type = new TypeToken<List<Reservation>>() {}.getType();
                reservations.addAll(Utils.getGson().fromJson(response, type));
            }
            ListView reservationsList = findViewById(R.id.reservationsList);
            reservationsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, reservations));
        });
    }
}
