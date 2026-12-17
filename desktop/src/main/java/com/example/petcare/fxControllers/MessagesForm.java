package com.example.petcare.fxControllers;

import com.example.petcare.hibernate.CustomHibernate;
import com.example.petcare.model.Message;
import com.example.petcare.model.Reservation;
import com.example.petcare.model.User;
import com.example.petcare.utils.FxUtils;
import jakarta.persistence.EntityManagerFactory;
import javafx.scene.control.*;

import java.time.LocalDateTime;

public class MessagesForm {
    public Label reservationLabel;
    public ListView<Message> messagesList;
    public TextArea messageField;

    private CustomHibernate customHibernate;
    private User currentUser;
    private Reservation reservation;

    public void setData(EntityManagerFactory entityManagerFactory, User currentUser, Reservation reservation) {
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        this.currentUser = currentUser;
        this.reservation = reservation;
        reservationLabel.setText(reservation.toString());

        messagesList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Message message, boolean empty) {
                super.updateItem(message, empty);
                if (empty || message == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(message.toString());
                    boolean unread = message.getReadAt() == null && message.getSender().getId() != currentUser.getId();
                    setStyle(unread ? "-fx-font-weight: bold; -fx-background-color: #fff3b0;" : "");
                }
            }
        });
        loadMessages();
    }

    private void loadMessages() {
        messagesList.getItems().setAll(customHibernate.getReservationMessages(reservation));
    }

    private boolean isReceiver() {
        return reservation.getService().getCompany().getId() == currentUser.getId();
    }

    public void readMessage() {
        Message message = messagesList.getSelectionModel().getSelectedItem();
        if (message == null) return;
        messageField.setText(message.getSender().getId() == currentUser.getId() ? message.getMessageBody() : "");
        if (isReceiver() && message.getReadAt() == null && message.getSender().getId() != currentUser.getId()) {
            message.setReadAt(LocalDateTime.now());
            customHibernate.update(message);
            messagesList.refresh();
        }
    }

    public void sendMessage() {
        if (messageField.getText().isBlank()) return;
        Message message = new Message();
        message.setSender(currentUser);
        message.setReservation(reservation);
        message.setMessageBody(messageField.getText());
        message.setDateCreated(LocalDateTime.now());
        customHibernate.create(message);
        messageField.clear();
        loadMessages();
    }

    public void deleteMessage() {
        Message message = messagesList.getSelectionModel().getSelectedItem();
        if (message == null) return;
        if (message.getSender().getId() != currentUser.getId()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Ištrinti galima tik savo žinutę");
            return;
        }
        customHibernate.delete(Message.class, message.getId());
        messageField.clear();
        loadMessages();
    }

    public void clearMessageField() {
        messagesList.getSelectionModel().clearSelection();
        messageField.clear();
    }

    public void editMessage() {
        Message message = messagesList.getSelectionModel().getSelectedItem();
        if (message == null) return;
        if (message.getSender().getId() != currentUser.getId()) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Klaida", "Redaguoti galima tik savo žinutę");
            return;
        }
        message.setMessageBody(messageField.getText());
        message.setEdited(true);
        customHibernate.update(message);
        messageField.clear();
        loadMessages();
    }
}
