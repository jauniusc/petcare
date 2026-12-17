package com.example.petcareandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.User;
import com.google.gson.JsonObject;

public class ReviewActivity extends AppCompatActivity {
    private int reservationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);
        reservationId = getIntent().getIntExtra("reservation_id", 0);
        User user = new SessionManager(this).getCurrentUser();
        boolean isClient = "Client".equals(user.getRole());
        findViewById(R.id.targetGroup).setVisibility(isClient ? View.VISIBLE : View.GONE);
        TextView reviewHint = findViewById(R.id.reviewHint);
        reviewHint.setText(isClient ? R.string.review_hint_client : R.string.review_hint_employee);
    }

    public void submitReview(View view) {
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        int rating = (int) ratingBar.getRating();
        if (rating < 1) {
            Toast.makeText(this, R.string.choose_rating, Toast.LENGTH_SHORT).show();
            return;
        }
        RadioButton companyRadio = findViewById(R.id.companyRadio);
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("reservationId", String.valueOf(reservationId));
        jsonObject.addProperty("rating", String.valueOf(rating));
        jsonObject.addProperty("messageBody", ((EditText) findViewById(R.id.reviewText)).getText().toString());
        jsonObject.addProperty("target", companyRadio.isChecked() ? "COMPANY" : "CAREGIVER");
        Utils.runRequest(this, Utils.HOME_URL + "/api/reviews", jsonObject.toString(), "POST", response -> {
            Toast.makeText(this, "OK".equals(response) ? getString(R.string.saved) : response, Toast.LENGTH_LONG).show();
            if ("OK".equals(response)) finish();
        });
    }
}
