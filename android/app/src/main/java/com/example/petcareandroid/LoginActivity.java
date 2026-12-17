package com.example.petcareandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
    }

    public void validateUser(View view) {
        EditText login = findViewById(R.id.loginField);
        EditText password = findViewById(R.id.passwordField);

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("username", login.getText().toString());
        jsonObject.addProperty("password", password.getText().toString());
        String info = new Gson().toJson(jsonObject);

        Utils.runRequest(this, Utils.HOME_URL + "/api/validateUser", info, "POST", response -> {
            if (Utils.isOk(response) && new SessionManager(this).saveUser(response)) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, R.string.login_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void openRegister(View view) {
        startActivity(new Intent(this, RegisterActivity.class));
    }
}
