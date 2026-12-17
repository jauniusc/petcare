package com.example.petcare.utils;
import javafx.scene.control.Alert;
import java.time.LocalDate;
import javafx.scene.control.DatePicker;
public class FxUtils {
    public static void generateAlert(Alert.AlertType alertType, String header, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle("Pet Care");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static LocalDate getDate(DatePicker datePicker) {
        String text = datePicker.getEditor().getText();
        if (text == null || text.isBlank()) return null;
        try {
            LocalDate date = datePicker.getConverter().fromString(text.trim());
            datePicker.setValue(date);
            return date;
        } catch (Exception e) {
            return null;
        }
    }
}
