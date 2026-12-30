package com.example.myttreclam;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AccueilActivity extends AppCompatActivity {

    private Button btnNouvelleReclamation;

    private TextView tvBienvenue;
    private TextView navAccueil, navReclamations;
    private TextView navAjouter, navNotifications, navDeconnexion;

    private LinearLayout layoutReclamationsRecentes;

    private DatabaseHelper db;
    private SessionManager session;

    private boolean afficherToutes = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        db = new DatabaseHelper(this);
        session = new SessionManager(this);

        if (!session.estConnecte()) {
            retournerLogin();
            return;
        }
        btnNouvelleReclamation = findViewById(R.id.btnNouvelleReclamation);
        tvBienvenue = findViewById(R.id.tvBienvenue);

        navAccueil = findViewById(R.id.navAccueil);
        navReclamations = findViewById(R.id.navReclamations);
        navAjouter = findViewById(R.id.navAjouter);
        navNotifications = findViewById(R.id.navNotifications);
        navDeconnexion = findViewById(R.id.navDeconnexion);

        layoutReclamationsRecentes =
                findViewById(R.id.layoutReclamationsRecentes);
        btnNouvelleReclamation.setOnClickListener(v -> ouvrirFormulaire());
        navAccueil.setOnClickListener(v -> {
            afficherToutes = false;
            afficherReclamations();
        });
        navReclamations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AccueilActivity.this,
                    ReclamationsActivity.class
            );
            startActivity(intent);
        });
        navAjouter.setOnClickListener(v -> ouvrirFormulaire());
        navNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AccueilActivity.this,
                    NotificationsActivity.class
            );
            startActivity(intent);
        });
        navDeconnexion.setOnClickListener(v -> {

            new AlertDialog.Builder(AccueilActivity.this)
                    .setTitle("Déconnexion")
                    .setMessage("Voulez-vous vraiment vous déconnecter ?")

                    .setPositiveButton("Déconnexion", (dialog, which) -> {


                        session.deconnecter();

                        retournerLogin();
                    })

                    .setNegativeButton("Annuler", null)
                    .show();
        });
    }

    private void retournerLogin() {

        Intent intent = new Intent(
                AccueilActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void ouvrirFormulaire() {

        Intent intent = new Intent(
                AccueilActivity.this,
                FormulReclamtionActivity.class
        );

        startActivity(intent);
    }


    private void afficherReclamations() {

        layoutReclamationsRecentes.removeAllViews();

        // Couleurs de navigation
        if (afficherToutes) {
            navAccueil.setTextColor(Color.parseColor("#9295B4"));
            navReclamations.setTextColor(Color.parseColor("#673DE6"));
        } else {
            navAccueil.setTextColor(Color.parseColor("#673DE6"));
            navReclamations.setTextColor(Color.parseColor("#9295B4"));
        }

        // Titre
        tvBienvenue.setText(
                afficherToutes ? "Mes réclamations" : "Bienvenue"
        );

        String telephone = session.getTelephone();

        String requete =
                "SELECT * FROM reclamations " +
                        "WHERE telephoneUtilisateur = ? " +
                        "ORDER BY id DESC";

        if (!afficherToutes) {
            requete += " LIMIT 3";
        }

        try (Cursor cursor = db.getReadableDatabase().rawQuery(
                requete,
                new String[]{telephone}
        )) {

            if (cursor.getCount() == 0) {

                TextView vide = new TextView(this);

                vide.setText("Aucune réclamation pour le moment.");
                vide.setTextSize(15);
                vide.setTextColor(Color.parseColor("#8589A8"));
                vide.setPadding(20, 25, 20, 25);

                layoutReclamationsRecentes.addView(vide);
                return;
            }

            while (cursor.moveToNext()) {

                String categorie = cursor.getString(
                        cursor.getColumnIndexOrThrow("categorie")
                );

                String message = cursor.getString(
                        cursor.getColumnIndexOrThrow("message")
                );

                String statut = cursor.getString(
                        cursor.getColumnIndexOrThrow("statut")
                );

                ajouterCarte(categorie, message, statut);
            }

        } catch (Exception e) {

            android.util.Log.e(
                    "ERREUR_SQLITE",
                    "Erreur de lecture des réclamations",
                    e
            );

            Toast.makeText(
                    this,
                    "Erreur lors du chargement des réclamations",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void ajouterCarte(
            String categorie,
            String message,
            String statut) {

        LinearLayout carte = new LinearLayout(this);
        carte.setOrientation(LinearLayout.VERTICAL);

        int padding = dp(18);
        carte.setPadding(padding, padding, padding, padding);
        GradientDrawable fond = new GradientDrawable();
        fond.setColor(Color.WHITE);
        fond.setCornerRadius(dp(18));
        fond.setStroke(dp(1), Color.parseColor("#E9DDFB"));

        carte.setBackground(fond);
        carte.setElevation(dp(3));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 0, dp(14));
        carte.setLayoutParams(params);
        TextView tvCategorie = new TextView(this);
        tvCategorie.setText(categorie);
        tvCategorie.setTextSize(17);
        tvCategorie.setTypeface(null, Typeface.BOLD);
        tvCategorie.setTextColor(Color.parseColor("#2816C8"));
        TextView tvMessage = new TextView(this);
        tvMessage.setText(message);
        tvMessage.setTextSize(14);
        tvMessage.setTextColor(Color.parseColor("#342A86"));
        tvMessage.setPadding(0, dp(10), 0, dp(10));
        TextView tvStatut = new TextView(this);
        tvStatut.setText("Statut : " + statut);
        tvStatut.setTextSize(13);
        tvStatut.setTypeface(null, Typeface.BOLD);
        tvStatut.setTextColor(Color.parseColor("#FF0D94"));

        carte.addView(tvCategorie);
        carte.addView(tvMessage);
        carte.addView(tvStatut);

        layoutReclamationsRecentes.addView(carte);
    }

    private int dp(int valeur) {
        return (int) (
                valeur * getResources().getDisplayMetrics().density
                        + 0.5f
        );
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (session != null && !session.estConnecte()) {
            retournerLogin();
            return;
        }

        if (layoutReclamationsRecentes != null) {
            afficherReclamations();
        }
    }
}