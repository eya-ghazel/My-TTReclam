package com.example.myttreclam;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ReclamationsActivity extends AppCompatActivity {

    private LinearLayout layoutToutesReclamations;

    private TextView navAccueil;
    private TextView navReclamations;
    private TextView navAjouter;
    private TextView navNotifications;
    private TextView navDeconnexion;

    private DatabaseHelper db;
    private SessionManager session;
    private String filtreActuel = "Toutes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_reclamations);
        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        if (!session.estConnecte()) {
            retournerLogin();
            return;
        }
        layoutToutesReclamations = findViewById(R.id.layoutToutesReclamations);

        navAccueil = findViewById(R.id.navAccueil);
        navReclamations = findViewById(R.id.navReclamations);
        navAjouter = findViewById(R.id.navAjouter);
        navNotifications = findViewById(R.id.navNotifications);
        navDeconnexion = findViewById(R.id.navDeconnexion);

        navAccueil.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ReclamationsActivity.this,
                    AccueilActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            startActivity(intent);
            finish();
        });

        navReclamations.setOnClickListener(v -> {
            afficherReclamations();
        });

        navAjouter.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ReclamationsActivity.this,
                    FormulReclamtionActivity.class
            );

            startActivity(intent);
        });

        navNotifications.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ReclamationsActivity.this,
                    NotificationsActivity.class
            );

            startActivity(intent);
        });

        navDeconnexion.setOnClickListener(v -> {

            new AlertDialog.Builder(ReclamationsActivity.this)

                    .setTitle("Déconnexion")

                    .setMessage(
                            "Voulez-vous vraiment vous déconnecter ?"
                    )

                    .setPositiveButton(
                            "Déconnexion",
                            (dialog, which) -> {

                                session.deconnecter();

                                retournerLogin();
                            }
                    )

                    .setNegativeButton("Annuler", null)

                    .show();
        });

        TextView filtreToutes = findViewById(R.id.filtreToutes);
        TextView filtreEnCours = findViewById(R.id.filtreEnCours);
        TextView filtreResolues = findViewById(R.id.filtreResolues);
        TextView filtreRejetees = findViewById(R.id.filtreRejetees);

        filtreToutes.setOnClickListener(v -> {
            filtreActuel = "Toutes";
            afficherReclamations();
        });

        filtreEnCours.setOnClickListener(v -> {
            filtreActuel = "En cours";
            afficherReclamations();
        });

        filtreResolues.setOnClickListener(v -> {
            filtreActuel = "Résolue";
            afficherReclamations();
        });

        filtreRejetees.setOnClickListener(v -> {
            filtreActuel = "Rejetée";
            afficherReclamations();
        });

        afficherReclamations();
    }

    private void retournerLogin() {

        Intent intent = new Intent(
                ReclamationsActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void afficherReclamations() {

        layoutToutesReclamations.removeAllViews();

        String telephone = session.getTelephone();

        String requete =
                "SELECT * FROM reclamations " +
                        "WHERE telephoneUtilisateur = ?";

        String[] arguments;

        if (filtreActuel.equals("Toutes")) {

            requete += " ORDER BY id DESC";

            arguments = new String[]{telephone};

        } else {

            requete += " AND statut = ? ORDER BY id DESC";

            arguments = new String[]{
                    telephone,
                    filtreActuel
            };
        }

        try (Cursor cursor = db.getReadableDatabase().rawQuery(
                requete,
                arguments
        )) {

            if (cursor.getCount() == 0) {

                TextView vide = new TextView(this);

                vide.setText("Aucune réclamation trouvée.");
                vide.setTextSize(15);
                vide.setTextColor(Color.parseColor("#8589A8"));
                vide.setPadding(dp(10), dp(25), dp(10), dp(25));

                layoutToutesReclamations.addView(vide);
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

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("dateCreation")
                );

                ajouterCarte(
                        categorie,
                        message,
                        statut,
                        date
                );
            }

        } catch (Exception e) {

            Log.e(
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
            String statut,
            String date) {

        LinearLayout carte = new LinearLayout(this);
        carte.setOrientation(LinearLayout.VERTICAL);

        carte.setPadding(
                dp(18),
                dp(18),
                dp(18),
                dp(18)
        );

        GradientDrawable fond = new GradientDrawable();

        fond.setColor(Color.WHITE);
        fond.setCornerRadius(dp(18));

        fond.setStroke(
                dp(1),
                Color.parseColor("#E9DDFB")
        );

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

        tvMessage.setPadding(
                0,
                dp(10),
                0,
                dp(10)
        );
        TextView tvStatut = new TextView(this);

        tvStatut.setText("Statut : " + statut);
        tvStatut.setTextSize(13);
        tvStatut.setTypeface(null, Typeface.BOLD);

        if ("Résolue".equals(statut)) {

            tvStatut.setTextColor(
                    Color.parseColor("#25A56A")
            );

        } else if ("Rejetée".equals(statut)) {

            tvStatut.setTextColor(
                    Color.parseColor("#E34A68")
            );

        } else {

            tvStatut.setTextColor(
                    Color.parseColor("#FF0D94")
            );
        }
        TextView tvDate = new TextView(this);

        tvDate.setText(
                date == null ? "" : "Date : " + date
        );

        tvDate.setTextSize(12);

        tvDate.setTextColor(
                Color.parseColor("#8589A8")
        );

        tvDate.setPadding(
                0,
                dp(8),
                0,
                0
        );

        carte.addView(tvCategorie);
        carte.addView(tvMessage);
        carte.addView(tvStatut);
        carte.addView(tvDate);

        layoutToutesReclamations.addView(carte);
    }

    private int dp(int valeur) {

        return (int) (
                valeur *
                        getResources().getDisplayMetrics().density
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

        if (layoutToutesReclamations != null) {
            afficherReclamations();
        }
    }
}