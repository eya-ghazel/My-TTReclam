package com.example.myttreclam;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "MyTTSession";
    private static final String KEY_TELEPHONE = "telephoneConnecte";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {

        prefs = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );
    }
    public void creerSession(String telephone) {

        prefs.edit()
                .putString(KEY_TELEPHONE, telephone)
                .apply();
    }
    public boolean estConnecte() {

        return !getTelephone().isEmpty();
    }
    public String getTelephone() {

        return prefs.getString(KEY_TELEPHONE, "");
    }
    public void deconnecter() {

        prefs.edit()
                .remove(KEY_TELEPHONE)
                .apply();
    }
}