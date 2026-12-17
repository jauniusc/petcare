package com.example.petcareandroid;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.petcareandroid.model.Message;

import java.util.List;

public class MessageAdapter extends ArrayAdapter<Message> {
    private final int currentUserId;

    public MessageAdapter(Context context, List<Message> messages, int currentUserId) {
        super(context, R.layout.message_item, messages);
        this.currentUserId = currentUserId;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.message_item, parent, false);
        }
        Message message = getItem(position);
        TextView messageText = convertView.findViewById(R.id.messageText);
        messageText.setText(message.toString());

        boolean unread = message.getReadAt() == null && message.getSender().getId() != currentUserId;
        messageText.setTypeface(null, unread ? Typeface.BOLD : Typeface.NORMAL);
        convertView.setBackgroundColor(unread ? ContextCompat.getColor(getContext(), R.color.unread_message) : Color.TRANSPARENT);
        return convertView;
    }
}
