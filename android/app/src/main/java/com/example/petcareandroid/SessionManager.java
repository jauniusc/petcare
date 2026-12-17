package com.example.petcareandroid;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.petcareandroid.model.User;
import com.google.gson.JsonParseException;

public class SessionManager {
    private static final String PREFERENCES_NAME = "user_session";
    private static final String KEY_USER = "user";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public boolean saveUser(String response) {
        User user = parseUser(response);
        if (user == null) return false;
        preferences.edit().putString(KEY_USER, Utils.getGson().toJson(user)).apply();
        return true;
    }

    public User getCurrentUser() {
        User user = parseUser(preferences.getString(KEY_USER, null));
        if (user == null) clearSession();
        return user;
    }

    public String getToken() {
        User user = parseUser(preferences.getString(KEY_USER, null));
        return user == null ? null : user.getToken();
    }

    public void clearSession() {
        preferences.edit().remove(KEY_USER).apply();
    }

    private User parseUser(String json) {
        if (json == null) return null;
        try {
            User user = Utils.getGson().fromJson(json, User.class);
            return user != null && user.getId() > 0 ? user : null;
        } catch (JsonParseException e) {
            return null;
        }
    }
}
