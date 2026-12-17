package com.example.petcareandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonObject;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
    }

    public void register(View view) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("username", ((EditText) findViewById(R.id.usernameField)).getText().toString());
        jsonObject.addProperty("password", ((EditText) findViewById(R.id.passwordField)).getText().toString());
        jsonObject.addProperty("name", ((EditText) findViewById(R.id.nameField)).getText().toString());
        jsonObject.addProperty("surname", ((EditText) findViewById(R.id.surnameField)).getText().toString());

        Utils.runRequest(this, Utils.HOME_URL + "/api/clients", jsonObject.toString(), "POST", response -> {
            if (Utils.isOk(response)) {
                Toast.makeText(this, R.string.register_ok, Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, R.string.register_failed, Toast.LENGTH_LONG).show();
            }
        });
    }
}
