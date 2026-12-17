package com.example.petcareandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.ScheduleData;
import com.example.petcareandroid.model.UnavailablePeriod;
import com.example.petcareandroid.model.WorkBreak;
import com.example.petcareandroid.model.WorkSchedule;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ScheduleActivity extends AppCompatActivity {
    private static final String[] DAYS = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
    private static final String[] TYPES = {"VACATION", "SERVICE_NOT_PROVIDED"};

    private ScheduleData data = new ScheduleData();
    private WorkSchedule selectedSchedule;
    private UnavailablePeriod selectedPeriod;
    private WorkBreak selectedBreak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);
        ((Spinner) findViewById(R.id.daySpinner)).setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, DAYS));
        ((Spinner) findViewById(R.id.typeSpinner)).setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TYPES));
        ((ListView) findViewById(R.id.scheduleList)).setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        ((ListView) findViewById(R.id.breaksList)).setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        ((ListView) findViewById(R.id.periodsList)).setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        ((ListView) findViewById(R.id.scheduleList)).setOnItemClickListener((p, v, position, id) -> {
            selectedSchedule = data.getWorkSchedules().get(position);
            showBreaks();
        });
        ((ListView) findViewById(R.id.breaksList)).setOnItemClickListener((p, v, position, id) -> selectedBreak = selectedSchedule.getBreaks().get(position));
        ((ListView) findViewById(R.id.periodsList)).setOnItemClickListener((p, v, position, id) -> selectedPeriod = data.getUnavailablePeriods().get(position));

        Utils.runRequest(this, Utils.HOME_URL + "/api/schedule/my", null, "GET", response -> {
            if (Utils.isOk(response)) data = Utils.getGson().fromJson(response, ScheduleData.class);
            refreshLists();
        });
    }

    private void refreshLists() {
        ListView scheduleList = findViewById(R.id.scheduleList);
        scheduleList.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, data.getWorkSchedules()));
        ((ListView) findViewById(R.id.periodsList)).setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, data.getUnavailablePeriods()));
        selectedPeriod = null;
        int index = data.getWorkSchedules().indexOf(selectedSchedule);
        if (index >= 0) {
            scheduleList.setItemChecked(index, true);
        } else {
            selectedSchedule = null;
        }
        showBreaks();
    }

    private void showBreaks() {
        selectedBreak = null;
        List<WorkBreak> breaks = selectedSchedule == null ? new ArrayList<>() : selectedSchedule.getBreaks();
        ((ListView) findViewById(R.id.breaksList)).setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, breaks));
    }

    private LocalDateTime dateTime(int id) {
        return LocalDateTime.parse(text(id).replace(" ", "T"));
    }

    private String text(int id) {
        return ((EditText) findViewById(id)).getText().toString().trim();
    }

    private void showError() {
        Toast.makeText(this, R.string.wrong_format, Toast.LENGTH_SHORT).show();
    }

    public void addDay(View view) {
        try {
            WorkSchedule schedule = new WorkSchedule();
            schedule.setDayOfWeek(((Spinner) findViewById(R.id.daySpinner)).getSelectedItem().toString());
            schedule.setStartTime(LocalTime.parse(text(R.id.startField)));
            schedule.setEndTime(LocalTime.parse(text(R.id.endField)));
            schedule.setMaxPets(Integer.parseInt(text(R.id.maxPetsField)));
            if (!schedule.getStartTime().isBefore(schedule.getEndTime()) || schedule.getMaxPets() < 1) {
                showError();
                return;
            }
            data.getWorkSchedules().removeIf(s -> s.getDayOfWeek().equals(schedule.getDayOfWeek()));
            data.getWorkSchedules().add(schedule);
            refreshLists();
        } catch (Exception e) {
            showError();
        }
    }

    public void removeDay(View view) {
        if (selectedSchedule == null) return;
        data.getWorkSchedules().remove(selectedSchedule);
        refreshLists();
    }

    public void addBreak(View view) {
        if (selectedSchedule == null) return;
        try {
            WorkBreak workBreak = new WorkBreak();
            workBreak.setBreakStart(LocalTime.parse(text(R.id.breakStartField)));
            workBreak.setBreakEnd(LocalTime.parse(text(R.id.breakEndField)));
            if (!workBreak.getBreakStart().isBefore(workBreak.getBreakEnd())) {
                showError();
                return;
            }
            selectedSchedule.getBreaks().add(workBreak);
            refreshLists();
        } catch (Exception e) {
            showError();
        }
    }

    public void removeBreak(View view) {
        if (selectedSchedule == null || selectedBreak == null) return;
        selectedSchedule.getBreaks().remove(selectedBreak);
        refreshLists();
    }

    public void addPeriod(View view) {
        try {
            UnavailablePeriod period = new UnavailablePeriod();
            period.setDateFrom(dateTime(R.id.periodFromField));
            period.setDateTo(dateTime(R.id.periodToField));
            period.setType(((Spinner) findViewById(R.id.typeSpinner)).getSelectedItem().toString());
            if (!period.getDateFrom().isBefore(period.getDateTo())) {
                showError();
                return;
            }
            data.getUnavailablePeriods().add(period);
            refreshLists();
        } catch (Exception e) {
            showError();
        }
    }

    public void removePeriod(View view) {
        if (selectedPeriod == null) return;
        data.getUnavailablePeriods().remove(selectedPeriod);
        refreshLists();
    }

    public void saveSchedule(View view) {
        Utils.runRequest(this, Utils.HOME_URL + "/api/schedule/my", Utils.getGson().toJson(data), "PUT", response -> {
            Toast.makeText(this, Utils.isOk(response) ? R.string.saved : R.string.action_failed, Toast.LENGTH_SHORT).show();
        });
    }
}
