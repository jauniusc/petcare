package com.example.petcareandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.FreeSlot;
import com.example.petcareandroid.model.Pet;
import com.example.petcareandroid.model.Service;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ServiceActivity extends AppCompatActivity {
    private int serviceId;
    private Service service;
    private final List<Pet> pets = new ArrayList<>();
    private final List<FreeSlot> slots = new ArrayList<>();
    private FreeSlot selectedSlot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);
        serviceId = getIntent().getIntExtra("service_id", 0);

        Utils.runRequest(this, Utils.HOME_URL + "/api/services/" + serviceId, null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            service = Utils.getGson().fromJson(response, Service.class);
            TextView serviceInfo = findViewById(R.id.serviceInfo);
            serviceInfo.setText(getString(R.string.service_info, service, service.getDescription(),
                    service.getServiceType(), service.getServiceLocation(), service.getAllowedSpecies(),
                    service.getMaxPetSize()));
        });
        Utils.runRequest(this, Utils.HOME_URL + "/api/pets/my", null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            Type type = new TypeToken<List<Pet>>() {}.getType();
            pets.addAll(Utils.getGson().fromJson(response, type));
            Spinner petSpinner = findViewById(R.id.petSpinner);
            petSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, pets));
        });
        ListView slotsList = findViewById(R.id.slotsList);
        slotsList.setOnItemClickListener((parent, view, position, id) -> selectedSlot = slots.get(position));
    }

    public void showSlots(View view) {
        String date = ((EditText) findViewById(R.id.dateField)).getText().toString().trim();
        Utils.runRequest(this, Utils.HOME_URL + "/api/services/" + serviceId + "/free-slots?date=" + date, null, "GET", response -> {
            slots.clear();
            selectedSlot = null;
            if (Utils.isOk(response)) {
                Type type = new TypeToken<List<FreeSlot>>() {}.getType();
                slots.addAll(Utils.getGson().fromJson(response, type));
            }
            ListView slotsList = findViewById(R.id.slotsList);
            slotsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, slots));
            slotsList.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
            if (slots.isEmpty()) Toast.makeText(this, R.string.no_free_slots, Toast.LENGTH_SHORT).show();
        });
    }

    public void reserve(View view) {
        Spinner petSpinner = findViewById(R.id.petSpinner);
        Pet pet = (Pet) petSpinner.getSelectedItem();
        if (pet == null || selectedSlot == null) {
            Toast.makeText(this, R.string.choose_pet_and_time, Toast.LENGTH_SHORT).show();
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("serviceId", String.valueOf(serviceId));
        jsonObject.addProperty("petId", String.valueOf(pet.getId()));
        jsonObject.addProperty("caregiverId", String.valueOf(selectedSlot.getCaregiver().getId()));
        jsonObject.addProperty("startTime", selectedSlot.getStart().toString());
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations", jsonObject.toString(), "POST", response -> {
            if (Utils.isOk(response)) {
                Toast.makeText(this, R.string.reservation_created, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.reservation_failed, Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void openCompany(View view) {
        if (service == null) return;
        Intent intent = new Intent(this, CompanyActivity.class);
        intent.putExtra("company_id", service.getCompany().getId());
        startActivity(intent);
    }
}
