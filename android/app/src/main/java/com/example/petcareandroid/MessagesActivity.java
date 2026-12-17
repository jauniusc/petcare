package com.example.petcareandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.petcareandroid.model.Message;
import com.example.petcareandroid.model.User;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MessagesActivity extends AppCompatActivity {
    private int reservationId;
    private User currentUser;
    private final List<Message> messages = new ArrayList<>();
    private Message selectedMessage;
    private EditText messageField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);
        reservationId = getIntent().getIntExtra("reservation_id", 0);
        currentUser = new SessionManager(this).getCurrentUser();
        messageField = findViewById(R.id.messageField);

        ListView messagesList = findViewById(R.id.messagesList);
        messagesList.setOnItemClickListener((parent, view, position, id) -> {
            selectedMessage = messages.get(position);
            if (selectedMessage.getSender().getId() == currentUser.getId()) {
                messageField.setText(selectedMessage.getMessageBody());
            } else if (selectedMessage.getReadAt() == null) {
                Utils.runRequest(this, Utils.HOME_URL + "/api/messages/" + selectedMessage.getId() + "/read", null, "PUT",
                        response -> loadMessages());
            }
        });
        loadMessages();
    }

    private void loadMessages() {
        Utils.runRequest(this, Utils.HOME_URL + "/api/reservations/" + reservationId + "/messages", null, "GET", response -> {
            messages.clear();
            if (Utils.isOk(response)) {
                Type type = new TypeToken<List<Message>>() {}.getType();
                messages.addAll(Utils.getGson().fromJson(response, type));
            }
            ListView messagesList = findViewById(R.id.messagesList);
            messagesList.setAdapter(new MessageAdapter(this, messages, currentUser.getId()));
        });
    }

    public void sendMessage(View view) {
        if (messageField.getText().toString().isEmpty()) return;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("reservationId", String.valueOf(reservationId));
        jsonObject.addProperty("messageBody", messageField.getText().toString());
        Utils.runRequest(this, Utils.HOME_URL + "/api/messages", jsonObject.toString(), "POST", response -> {
            messageField.setText("");
            loadMessages();
        });
    }

    public void deleteMessage(View view) {
        if (selectedMessage == null || selectedMessage.getSender().getId() != currentUser.getId()) {
            Toast.makeText(this, R.string.only_own_message_delete, Toast.LENGTH_SHORT).show();
            return;
        }
        Utils.runRequest(this, Utils.HOME_URL + "/api/messages/" + selectedMessage.getId(), null, "DELETE", response -> {
            messageField.setText("");
            selectedMessage = null;
            loadMessages();
        });
    }

    public void clearMessage(View view) {
        messageField.setText("");
        selectedMessage = null;
    }

    public void editMessage(View view) {
        if (selectedMessage == null || selectedMessage.getSender().getId() != currentUser.getId()) {
            Toast.makeText(this, R.string.only_own_message, Toast.LENGTH_SHORT).show();
            return;
        }
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("messageBody", messageField.getText().toString());
        Utils.runRequest(this, Utils.HOME_URL + "/api/messages/" + selectedMessage.getId(), jsonObject.toString(), "PUT", response -> {
            messageField.setText("");
            selectedMessage = null;
            loadMessages();
        });
    }
}
