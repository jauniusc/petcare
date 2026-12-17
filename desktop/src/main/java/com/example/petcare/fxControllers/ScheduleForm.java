package com.example.petcare.fxControllers;

import com.example.petcare.hibernate.CustomHibernate;
import com.example.petcare.model.*;
import com.example.petcare.utils.FxUtils;
import jakarta.persistence.EntityManagerFactory;
import javafx.scene.control.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class ScheduleForm {
    public Label employeeLabel;
    public ListView<WorkSchedule> scheduleList;
    public ComboBox<DayOfWeek> dayField;
    public TextField startTimeField;
    public TextField endTimeField;
    public TextField maxPetsField;
    public ListView<WorkBreak> breaksList;
    public TextField breakStartField;
    public TextField breakEndField;
    public ListView<UnavailablePeriod> periodsList;
    public DatePicker periodFromDate;
    public TextField periodFromTime;
    public DatePicker periodToDate;
    public TextField periodToTime;
    public ComboBox<UnavailabilityType> periodTypeField;

    private CustomHibernate customHibernate;
    private Employee employee;

    public void setData(EntityManagerFactory entityManagerFactory, Employee employee) {
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        this.employee = employee;
        employeeLabel.setText(employee.toString());
        dayField.getItems().setAll(DayOfWeek.values());
        periodTypeField.getItems().setAll(UnavailabilityType.values());
        loadData();
    }

    private void loadData() {
        scheduleList.getItems().setAll(customHibernate.getRecordsByField(WorkSchedule.class, "employee.id", employee.getId()));
        periodsList.getItems().setAll(customHibernate.getRecordsByField(UnavailablePeriod.class, "employee.id", employee.getId()));
        breaksList.getItems().clear();
    }

    public void setScheduleForUpdate() {
        WorkSchedule schedule = scheduleList.getSelectionModel().getSelectedItem();
        if (schedule == null) return;
        dayField.setValue(schedule.getDayOfWeek());
        startTimeField.setText(schedule.getStartTime().toString());
        endTimeField.setText(schedule.getEndTime().toString());
        maxPetsField.setText(String.valueOf(schedule.getMaxPets()));
        breaksList.getItems().setAll(schedule.getBreaks());
    }

    private boolean setScheduleValues(WorkSchedule schedule) {
        try {
            schedule.setDayOfWeek(dayField.getValue());
            schedule.setStartTime(LocalTime.parse(startTimeField.getText().trim()));
            schedule.setEndTime(LocalTime.parse(endTimeField.getText().trim()));
            schedule.setMaxPets(Integer.parseInt(maxPetsField.getText().trim()));
        } catch (Exception e) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Laikas formatu HH:mm, max gyvūnų - skaičius");
            return false;
        }
        if (schedule.getDayOfWeek() == null || !schedule.getStartTime().isBefore(schedule.getEndTime()) || schedule.getMaxPets() < 1) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pasirinkite dieną; pradžia turi būti anksčiau nei pabaiga; max gyvūnų >= 1");
            return false;
        }
        return true;
    }

    public void createSchedule() {
        if (customHibernate.getScheduleForDay(employee, dayField.getValue()) != null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Šiai dienai darbo laikas jau įvestas - atnaujinkite jį");
            return;
        }
        WorkSchedule schedule = new WorkSchedule();
        schedule.setEmployee(employee);
        if (!setScheduleValues(schedule)) return;
        customHibernate.create(schedule);
        loadData();
    }

    public void updateSchedule() {
        WorkSchedule schedule = scheduleList.getSelectionModel().getSelectedItem();
        if (schedule == null || !setScheduleValues(schedule)) return;
        customHibernate.update(schedule);
        loadData();
    }

    public void deleteSchedule() {
        WorkSchedule schedule = scheduleList.getSelectionModel().getSelectedItem();
        if (schedule == null) return;
        customHibernate.delete(WorkSchedule.class, schedule.getId());
        loadData();
    }

    public void addBreak() {
        WorkSchedule schedule = scheduleList.getSelectionModel().getSelectedItem();
        if (schedule == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pirmiausia pasirinkite darbo dieną");
            return;
        }
        try {
            WorkBreak workBreak = new WorkBreak();
            workBreak.setWorkSchedule(schedule);
            workBreak.setBreakStart(LocalTime.parse(breakStartField.getText().trim()));
            workBreak.setBreakEnd(LocalTime.parse(breakEndField.getText().trim()));
            if (!workBreak.getBreakStart().isBefore(workBreak.getBreakEnd())) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pertraukos pradžia turi būti anksčiau nei pabaiga");
                return;
            }
            customHibernate.create(workBreak);
            loadData();
            selectSchedule(schedule.getId());
            clearBreakFields();
        } catch (Exception e) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Laikas formatu HH:mm");
        }
    }

    public void removeBreak() {
        WorkSchedule schedule = scheduleList.getSelectionModel().getSelectedItem();
        WorkBreak workBreak = breaksList.getSelectionModel().getSelectedItem();
        if (schedule == null || workBreak == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pasirinkite darbo dieną ir jos pertrauką");
            return;
        }
        schedule.getBreaks().removeIf(b -> b.getId() == workBreak.getId());
        customHibernate.update(schedule);
        loadData();
        selectSchedule(schedule.getId());
    }

    private void selectSchedule(int scheduleId) {
        for (WorkSchedule schedule : scheduleList.getItems()) {
            if (schedule.getId() == scheduleId) {
                scheduleList.getSelectionModel().select(schedule);
                setScheduleForUpdate();
            }
        }
    }

    public void clearScheduleFields() {
        scheduleList.getSelectionModel().clearSelection();
        dayField.setValue(null);
        startTimeField.clear();
        endTimeField.clear();
        maxPetsField.clear();
        breaksList.getItems().clear();
        clearBreakFields();
    }

    public void clearBreakFields() {
        breaksList.getSelectionModel().clearSelection();
        breakStartField.clear();
        breakEndField.clear();
    }

    public void clearPeriodFields() {
        periodsList.getSelectionModel().clearSelection();
        periodTypeField.setValue(null);
        periodFromDate.setValue(null);
        periodFromDate.getEditor().clear();
        periodFromTime.clear();
        periodToDate.setValue(null);
        periodToDate.getEditor().clear();
        periodToTime.clear();
    }

    public void addPeriod() {
        LocalDate dateFrom = FxUtils.getDate(periodFromDate);
        LocalDate dateTo = FxUtils.getDate(periodToDate);
        if (dateFrom == null || dateTo == null || periodTypeField.getValue() == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite tipą ir abi datas");
            return;
        }
        try {
            UnavailablePeriod period = new UnavailablePeriod();
            period.setEmployee(employee);
            period.setType(periodTypeField.getValue());
            period.setDateFrom(dateFrom.atTime(LocalTime.parse(periodFromTime.getText().trim())));
            period.setDateTo(dateTo.atTime(LocalTime.parse(periodToTime.getText().trim())));
            if (!period.getDateFrom().isBefore(period.getDateTo())) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Pradžia turi būti anksčiau nei pabaiga");
                return;
            }
            customHibernate.create(period);
            loadData();
            clearPeriodFields();
        } catch (Exception e) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Laikas formatu HH:mm");
        }
    }

    public void removePeriod() {
        UnavailablePeriod period = periodsList.getSelectionModel().getSelectedItem();
        if (period == null) return;
        customHibernate.delete(UnavailablePeriod.class, period.getId());
        loadData();
    }
}
