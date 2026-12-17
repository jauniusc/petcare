package com.example.petcare.fxControllers;

import com.example.petcare.hibernate.CustomHibernate;
import com.example.petcare.model.Service;
import com.example.petcare.utils.FreeSlot;
import com.example.petcare.utils.FxUtils;
import jakarta.persistence.EntityManagerFactory;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;

import java.time.LocalDate;
import java.util.List;

public class CalendarForm {
    public ComboBox<Service> serviceField;
    public DatePicker dateField;
    public ListView<FreeSlot> freeSlotsList;

    private CustomHibernate customHibernate;

    public void setData(EntityManagerFactory entityManagerFactory, List<Service> services) {
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        serviceField.getItems().setAll(services);
    }

    public void showFreeSlots() {
        LocalDate date = FxUtils.getDate(dateField);
        if (serviceField.getValue() == null || date == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Trūksta duomenų", "Pasirinkite paslaugą ir datą");
            return;
        }
        List<FreeSlot> slots = customHibernate.getFreeSlots(serviceField.getValue(), date, null);
        freeSlotsList.getItems().setAll(slots);
        if (slots.isEmpty()) {
            FxUtils.generateAlert(Alert.AlertType.INFORMATION, "Kalendorius", "Šią dieną laisvų laikų nėra");
        }
    }
}
