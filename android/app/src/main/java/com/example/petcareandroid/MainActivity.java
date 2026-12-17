package com.example.petcareandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.User;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        User user = new SessionManager(this).getCurrentUser();
        if (user == null) {
            logout(null);
            return;
        }
        TextView welcomeText = findViewById(R.id.welcomeText);
        welcomeText.setText(user.toString());

        boolean isClient = "Client".equals(user.getRole());
        findViewById(R.id.petsButton).setVisibility(isClient ? View.VISIBLE : View.GONE);
        findViewById(R.id.searchButton).setVisibility(isClient ? View.VISIBLE : View.GONE);
        findViewById(R.id.scheduleButton).setVisibility(isClient ? View.GONE : View.VISIBLE);
    }

    public void openPets(View view) {
        startActivity(new Intent(this, PetsActivity.class));
    }

    public void openSearch(View view) {
        startActivity(new Intent(this, SearchActivity.class));
    }

    public void openReservations(View view) {
        startActivity(new Intent(this, ReservationsActivity.class));
    }

    public void openSchedule(View view) {
        startActivity(new Intent(this, ScheduleActivity.class));
    }

    public void logout(View view) {
        new SessionManager(this).clearSession();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
