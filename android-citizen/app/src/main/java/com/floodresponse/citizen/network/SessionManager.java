package com.floodresponse.citizen.network;

import android.content.Context;
import android.content.SharedPreferences;
import com.floodresponse.citizen.data.model.User;
import com.google.gson.Gson;

public class SessionManager {

    private static final String PREF_NAME = "floodguard_session";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_USER_JSON = "auth_user_json";

    private static SessionManager instance;
    private final SharedPreferences prefs;
    private final Gson gson;

    private SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
    }

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SessionManager must be initialized with Context");
        }
        return instance;
    }

    public void saveSession(String token, User user) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_AUTH_TOKEN, token);
        if (user != null) {
            editor.putString(KEY_USER_JSON, gson.toJson(user));
        }
        editor.apply();
    }

    public String getAuthToken() {
        return prefs.getString(KEY_AUTH_TOKEN, null);
    }

    public boolean hasAuthToken() {
        String token = getAuthToken();
        return token != null && !token.trim().isEmpty();
    }

    public User getUser() {
        String json = prefs.getString(KEY_USER_JSON, null);
        if (json != null) {
            try {
                return gson.fromJson(json, User.class);
            } catch (Exception ignored) {}
        }
        return null;
    }

    public void updateUser(User user) {
        if (user != null) {
            prefs.edit().putString(KEY_USER_JSON, gson.toJson(user)).apply();
        }
    }

    public boolean isLoggedIn() {
        return getUser() != null;
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
