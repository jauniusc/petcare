package com.example.petcareandroid;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.Service;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
    private static final String[] TYPES = {"", "VETERINARY", "GROOMING", "PET_SITTING", "WALKING"};
    private static final String[] SPECIES = {"", "DOG", "CAT", "BIRD", "RODENT"};
    private static final String[] SIZES = {"", "SMALL", "MEDIUM", "LARGE"};
    private static final String[] LOCATIONS = {"", "AT_PROVIDER", "AT_CLIENT"};
    private static final String[] SORTS = {"price", "rating", "popularity"};

    private final List<Service> services = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        setSpinner(R.id.typeSpinner, TYPES);
        setSpinner(R.id.speciesSpinner, SPECIES);
        setSpinner(R.id.sizeSpinner, SIZES);
        setSpinner(R.id.locationSpinner, LOCATIONS);
        setSpinner(R.id.sortSpinner, SORTS);

        ListView resultsList = findViewById(R.id.resultsList);
        resultsList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(SearchActivity.this, ServiceActivity.class);
            intent.putExtra("service_id", services.get(position).getId());
            startActivity(intent);
        });
    }

    private void setSpinner(int id, String[] values) {
        Spinner spinner = findViewById(id);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, values));
    }

    private String text(int id) {
        return ((EditText) findViewById(id)).getText().toString().trim();
    }

    private String spinner(int id) {
        return ((Spinner) findViewById(id)).getSelectedItem().toString();
    }

    private void addParam(StringBuilder url, String name, String value) {
        if (!value.isEmpty()) url.append("&").append(name).append("=").append(Uri.encode(value));
    }

    public void search(View view) {
        StringBuilder url = new StringBuilder(Utils.HOME_URL + "/api/services/search?sort=" + spinner(R.id.sortSpinner));
        addParam(url, "type", spinner(R.id.typeSpinner));
        addParam(url, "minPrice", text(R.id.minPriceField));
        addParam(url, "maxPrice", text(R.id.maxPriceField));
        addParam(url, "city", text(R.id.cityField));
        if (!text(R.id.dateField).isEmpty() && !text(R.id.timeField).isEmpty()) {
            addParam(url, "dateTime", text(R.id.dateField) + "T" + text(R.id.timeField));
        }
        addParam(url, "species", spinner(R.id.speciesSpinner));
        addParam(url, "size", spinner(R.id.sizeSpinner));
        addParam(url, "maxDuration", text(R.id.maxDurationField));
        addParam(url, "minRating", text(R.id.minRatingField));
        addParam(url, "location", spinner(R.id.locationSpinner));
        if (((CheckBox) findViewById(R.id.availableCheck)).isChecked()) url.append("&onlyAvailable=true");

        Utils.runRequest(this, url.toString(), null, "GET", response -> {
            services.clear();
            if (Utils.isOk(response)) {
                Type type = new TypeToken<List<Service>>() {}.getType();
                services.addAll(Utils.getGson().fromJson(response, type));
            }
            ListView resultsList = findViewById(R.id.resultsList);
            resultsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, services));
        });
    }
}
