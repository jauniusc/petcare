package com.example.petcareandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.Pet;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PetsActivity extends AppCompatActivity {
    private static final String[] SPECIES = {"DOG", "CAT", "BIRD", "RODENT"};
    private static final String[] SIZES = {"SMALL", "MEDIUM", "LARGE"};

    private final List<Pet> pets = new ArrayList<>();
    private Pet selectedPet;
    private EditText petNameField;
    private Spinner speciesSpinner;
    private Spinner sizeSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pets);
        petNameField = findViewById(R.id.petNameField);
        speciesSpinner = findViewById(R.id.speciesSpinner);
        sizeSpinner = findViewById(R.id.sizeSpinner);
        speciesSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, SPECIES));
        sizeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, SIZES));

        ListView petsList = findViewById(R.id.petsList);
        petsList.setOnItemClickListener((parent, view, position, id) -> {
            selectedPet = pets.get(position);
            petNameField.setText(selectedPet.getName());
            speciesSpinner.setSelection(Arrays.asList(SPECIES).indexOf(selectedPet.getSpecies()));
            sizeSpinner.setSelection(Arrays.asList(SIZES).indexOf(selectedPet.getSize()));
        });
        loadPets();
    }

    private void loadPets() {
        Utils.runRequest(this, Utils.HOME_URL + "/api/pets/my", null, "GET", response -> {
            if (!Utils.isOk(response)) return;
            Type type = new TypeToken<List<Pet>>() {}.getType();
            pets.clear();
            pets.addAll(Utils.getGson().fromJson(response, type));
            ListView petsList = findViewById(R.id.petsList);
            petsList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, pets));
        });
    }

    private String getPetJson() {
        Pet pet = new Pet();
        pet.setName(petNameField.getText().toString());
        pet.setSpecies(speciesSpinner.getSelectedItem().toString());
        pet.setSize(sizeSpinner.getSelectedItem().toString());
        return Utils.getGson().toJson(pet);
    }

    public void clearPet(View view) {
        selectedPet = null;
        petNameField.setText("");
        speciesSpinner.setSelection(0);
        sizeSpinner.setSelection(0);
    }

    public void createPet(View view) {
        if (petNameField.getText().toString().isEmpty()) return;
        Utils.runRequest(this, Utils.HOME_URL + "/api/pets", getPetJson(), "POST", response -> loadPets());
    }

    public void updatePet(View view) {
        if (selectedPet == null) return;
        Utils.runRequest(this, Utils.HOME_URL + "/api/pets/" + selectedPet.getId(), getPetJson(), "PUT", response -> loadPets());
    }

    public void deletePet(View view) {
        if (selectedPet == null) return;
        Utils.runRequest(this, Utils.HOME_URL + "/api/pets/" + selectedPet.getId(), null, "DELETE", response -> {
            if (!"OK".equals(response)) Toast.makeText(this, response, Toast.LENGTH_SHORT).show();
            selectedPet = null;
            loadPets();
        });
    }
}
