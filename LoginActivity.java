
package com.example.myttreclam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etTelephone, etMotDePasse;
    Button btnConnexion;
    TextView tvInscription;
    CheckBox cbRemember;

    DatabaseHelper db;
    SessionManager session;

    private static final String PREF_NAME = "MyTTReclamPrefs";
    private static final String KEY_TELEPHONE = "telephone";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.estConnecte()) {
            ouvrirAccueil();
            return;
        }

        setContentView(R.layout.activity_login);
        etTelephone = findViewById(R.id.etTelephone);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        btnConnexion = findViewById(R.id.btnConnexion);
        tvInscription = findViewById(R.id.tvInscription);
        cbRemember = findViewById(R.id.cbRemember);

        db = new DatabaseHelper(this);

        SharedPreferences prefs = getSharedPreferences(
                PREF_NAME,
                MODE_PRIVATE
        );

        String savedPhone = prefs.getString(KEY_TELEPHONE, "");

        if (!savedPhone.isEmpty()) {
            etTelephone.setText(savedPhone);
            cbRemember.setChecked(true);
        }

        btnConnexion.setOnClickListener(v -> connecter());

        tvInscription.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    ConnexionActivity.class
            );
            startActivity(intent);
        });
        cbRemember.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                prefs.edit()
                        .remove(KEY_TELEPHONE)
                        .apply();
            }
        });
    }

    private void connecter() {

        String telephone = etTelephone.getText()
                .toString().trim();

        String mdp = etMotDePasse.getText()
                .toString();
        if (TextUtils.isEmpty(telephone)) {
            etTelephone.setError("Entrez votre numéro de téléphone");
            etTelephone.requestFocus();
            return;
        }

        if (!telephone.matches("[0-9]{8}")) {
            etTelephone.setError("Le numéro doit contenir 8 chiffres");
            etTelephone.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(mdp)) {
            etMotDePasse.setError("Entrez votre mot de passe");
            etMotDePasse.requestFocus();
            return;
        }
        boolean existe = db.verifierUtilisateur(
                telephone,
                mdp
        );

        if (existe) {

            session.creerSession(telephone);
            SharedPreferences prefs = getSharedPreferences(
                    PREF_NAME,
                    MODE_PRIVATE
            );

            if (cbRemember.isChecked()) {
                prefs.edit()
                        .putString(KEY_TELEPHONE, telephone)
                        .apply();
            } else {
                prefs.edit()
                        .remove(KEY_TELEPHONE)
                        .apply();
            }

            Toast.makeText(
                    this,
                    "Connexion réussie ! Bienvenue ❤️",
                    Toast.LENGTH_SHORT
            ).show();

            ouvrirAccueil();

        } else {

            Toast.makeText(
                    this,
                    "Numéro ou mot de passe incorrect",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void ouvrirAccueil() {

        Intent intent = new Intent(
                LoginActivity.this,
                AccueilActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
