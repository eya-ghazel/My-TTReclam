
package com.example.myttreclam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ConnexionActivity extends AppCompatActivity {

    EditText etNom, etPrenom, etTelephone, etMotDePasse;
    Button btnInscription;
    TextView tvConnexion;

    DatabaseHelper db;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connexion);

        // Initialisation des composants
        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etTelephone = findViewById(R.id.etTelephone);
        etMotDePasse = findViewById(R.id.etMotDePasse);

        btnInscription = findViewById(R.id.btnInscription);
        tvConnexion = findViewById(R.id.tvConnexion);
        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        btnInscription.setOnClickListener(v -> inscrire());
        tvConnexion.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ConnexionActivity.this,
                    LoginActivity.class
            );
            startActivity(intent);
            finish();
        });
    }

    private void inscrire() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();
        String mdp = etMotDePasse.getText().toString().trim();

        // Vérification des champs vides
        if (nom.isEmpty() || prenom.isEmpty()
                || telephone.isEmpty() || mdp.isEmpty()) {

            Toast.makeText(this,
                    "Veuillez remplir tous les champs",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (!telephone.matches("\\d{8}")) {

            etTelephone.setError(
                    "Le numéro doit contenir 8 chiffres"
            );
            etTelephone.requestFocus();
            return;
        }
        if (mdp.length() < 6) {

            etMotDePasse.setError(
                    "Le mot de passe doit contenir au moins 6 caractères"
            );
            etMotDePasse.requestFocus();
            return;
        }
        if (db.telephoneExiste(telephone)) {

            etTelephone.setError("Numéro déjà utilisé");
            etTelephone.requestFocus();

            Toast.makeText(this,
                    "Ce numéro de téléphone est déjà utilisé.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        boolean resultat = db.inscrireUtilisateurs(
                nom, prenom, telephone, mdp
        );

        if (resultat) {

            // Création de session après inscription
            session.creerSession(telephone);

            Toast.makeText(this,
                    "Inscription réussie !", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(
                    ConnexionActivity.this,
                    AccueilActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(this,
                    "Erreur lors de l'inscription",
                    Toast.LENGTH_LONG).show();
        }
    }
}
