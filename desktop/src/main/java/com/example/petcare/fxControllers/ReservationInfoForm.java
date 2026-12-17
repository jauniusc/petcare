package com.example.petcare.fxControllers;

import com.example.petcare.hibernate.CustomHibernate;
import com.example.petcare.model.Incident;
import com.example.petcare.model.Reservation;
import jakarta.persistence.EntityManagerFactory;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;

public class ReservationInfoForm {
    public Label reservationLabel;
    public TextArea infoField;
    public ListView<Incident> incidentsList;
    public ListView<String> photosList;
    public ImageView photoView;

    private List<String> photos;

    public void setData(EntityManagerFactory entityManagerFactory, Reservation reservation) {
        CustomHibernate customHibernate = new CustomHibernate(entityManagerFactory);
        reservationLabel.setText(reservation.toString());
        infoField.setText("Klientas: " + reservation.getClient()
                + "\nGyvūnas: " + reservation.getPet()
                + "\nPrižiūrėtojas: " + reservation.getCaregiver()
                + "\nUžsakytas laikas: " + reservation.getStartTime() + " - " + reservation.getEndTime()
                + "\nBūsena: " + reservation.getStatus()
                + "\nFaktinė pradžia: " + valueOrDash(reservation.getActualStart())
                + "\nFaktinė pabaiga: " + valueOrDash(reservation.getActualEnd())
                + "\nAtlikti veiksmai: " + valueOrDash(reservation.getPerformedActions())
                + "\nNueitas atstumas (km): " + valueOrDash(reservation.getDistanceKm())
                + "\nPamaitintas: " + (reservation.isFed() ? "taip" : "ne"));

        incidentsList.getItems().setAll(customHibernate.getRecordsByField(Incident.class, "reservation.id", reservation.getId()));

        photos = customHibernate.getReservationPhotos(reservation);
        for (int i = 1; i <= photos.size(); i++) {
            photosList.getItems().add("Nuotrauka " + i);
        }
    }

    private String valueOrDash(Object value) {
        return value == null ? "-" : value.toString();
    }

    public void showPhoto() {
        int index = photosList.getSelectionModel().getSelectedIndex();
        if (index < 0) return;
        byte[] bytes = Base64.getDecoder().decode(photos.get(index));
        photoView.setImage(new Image(new ByteArrayInputStream(bytes)));
    }
}
