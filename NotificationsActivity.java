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
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class NotificationsActivity extends AppCompatActivity {

    private LinearLayout layoutNotifications;
    private TextView tvCompteur;

    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_notifications);
        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        if (!session.estConnecte()) {
            retournerLogin();
            return;
        }
        layoutNotifications = findViewById(R.id.layoutNotifications);
        tvCompteur = findViewById(R.id.tvCompteur);
        TextView navAccueil = findViewById(R.id.navAccueil);
        TextView navReclamations = findViewById(R.id.navReclamations);
        TextView navAjouter = findViewById(R.id.navAjouter);
        TextView navNotifications = findViewById(R.id.navNotifications);
        TextView navDeconnexion = findViewById(R.id.navDeconnexion);
        navAccueil.setOnClickListener(v -> {
            Intent intent = new Intent(
                    NotificationsActivity.this, AccueilActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            startActivity(intent);
            finish();
        });
        navReclamations.setOnClickListener(v -> {
            Intent intent = new Intent(
                    NotificationsActivity.this, ReclamationsActivity.class);
            startActivity(intent);
            finish();
        });
        navAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(
                    NotificationsActivity.this,
                    FormulReclamtionActivity.class
            );

            startActivity(intent);
        });
        navNotifications.setOnClickListener(v -> {
            afficherNotifications();
        });
        navDeconnexion.setOnClickListener(v -> {
            new AlertDialog.Builder(NotificationsActivity.this)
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
        afficherNotifications();
    }
    private void retournerLogin() {
        Intent intent = new Intent(
                NotificationsActivity.this,
                LoginActivity.class
        );
        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );
        startActivity(intent);
        finish();
    }
    private void afficherNotifications() {
        layoutNotifications.removeAllViews();
        String telephone = session.getTelephone();
        try (Cursor cursor = db.getNotifications(telephone)) {
            if (cursor.getCount() == 0) {
                afficherMessageVide();
            } else {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );
                    String titre = cursor.getString(
                            cursor.getColumnIndexOrThrow("titre")
                    );
                    String message = cursor.getString(
                            cursor.getColumnIndexOrThrow("message")
                    );
                    String categorie = cursor.getString(
                            cursor.getColumnIndexOrThrow("categorie")
                    );
                    String date = cursor.getString(
                            cursor.getColumnIndexOrThrow("dateCreation")
                    );
                    int estLue = cursor.getInt(
                            cursor.getColumnIndexOrThrow("estLue")
                    );
                    ajouterCarte(
                            id,
                            titre,
                            message,
                            categorie,
                            date,
                            estLue
                    );
                }
            }
            int compteur = db.compterNotificationsNonLues(telephone);
            tvCompteur.setText(String.valueOf(compteur));
        } catch (Exception e) {
            Log.e(
                    "ERREUR_SQLITE",
                    "Erreur lors du chargement des notifications",
                    e
            );
            Toast.makeText(
                    NotificationsActivity.this,
                    "Erreur lors du chargement des notifications",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void afficherMessageVide() {

        TextView vide = new TextView(this);

        vide.setText("Aucune notification pour le moment");
        vide.setTextSize(15);

        vide.setTextColor(
                Color.parseColor("#8589A8")
        );

        vide.setPadding(
                dp(10),
                dp(25),
                dp(10),
                dp(25)
        );

        layoutNotifications.addView(vide);
    }
    private void ajouterCarte(
            int id,
            String titre,
            String message,
            String categorie,
            String date,
            int estLue) {

        LinearLayout carte = new LinearLayout(this);
        carte.setOrientation(LinearLayout.VERTICAL);
        carte.setPadding(
                dp(18),
                dp(18),
                dp(18),
                dp(18)
        );
        GradientDrawable fond = new GradientDrawable();
        fond.setCornerRadius(dp(20));
        if (estLue == 0) {
            fond.setColor(
                    Color.parseColor("#FFF0FA")
            );
            fond.setStroke(
                    dp(1),
                    Color.parseColor("#FFD2EE")
            );
        } else {
            fond.setColor(Color.WHITE);
            fond.setStroke(
                    dp(1),
                    Color.parseColor("#E9DDFB")
            );
        }

        carte.setBackground(fond);
        carte.setElevation(dp(3));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(
                0,
                0,
                0,
                dp(15)
        );

        carte.setLayoutParams(params);

        TextView tvTitre = new TextView(this);

        tvTitre.setText(titre);
        tvTitre.setTextSize(17);

        tvTitre.setTypeface(
                null,
                Typeface.BOLD
        );

        tvTitre.setTextColor(
                Color.parseColor("#302080")
        );
        TextView tvMessage = new TextView(this);

        tvMessage.setText(message);
        tvMessage.setTextSize(14);

        tvMessage.setTextColor(
                Color.parseColor("#342A86")
        );

        tvMessage.setPadding(
                0,
                dp(8),
                0,
                dp(8)
        );
        TextView tvCategorie = new TextView(this);

        tvCategorie.setText(
                categorie == null ? "" : categorie
        );

        tvCategorie.setTextSize(12);

        tvCategorie.setTextColor(
                Color.parseColor("#673DE6")
        );
        TextView tvDate = new TextView(this);
        tvDate.setText(
                date == null ? "" : date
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

        TextView tvEtat = new TextView(this);
        if (estLue == 0) {
            tvEtat.setText("● Non lue");

            tvEtat.setTextColor(
                    Color.parseColor("#F02F98")
            );

        } else {

            tvEtat.setText("✓ Lue");

            tvEtat.setTextColor(
                    Color.parseColor("#8589A8")
            );
        }

        tvEtat.setTextSize(12);

        tvEtat.setPadding(
                0,
                dp(8),
                0,
                0
        );
        carte.addView(tvTitre);
        carte.addView(tvMessage);
        carte.addView(tvCategorie);
        carte.addView(tvDate);
        carte.addView(tvEtat);
        carte.setOnClickListener(v -> {

            if (estLue == 0) {

                db.marquerNotificationLue(
                        id,
                        session.getTelephone()
                );
                afficherNotifications();
            }
        });
        carte.setOnLongClickListener(v -> {

            PopupMenu popupMenu = new PopupMenu(
                    NotificationsActivity.this,
                    carte
            );

            popupMenu.getMenu().add("Supprimer");

            popupMenu.setOnMenuItemClickListener(item -> {

                new AlertDialog.Builder(
                        NotificationsActivity.this
                )

                        .setTitle("Supprimer la notification")

                        .setMessage(
                                "Voulez-vous vraiment supprimer cette notification ?"
                        )

                        .setPositiveButton(
                                "Supprimer",
                                (dialog, which) -> {

                                    boolean supprimee =
                                            db.supprimerNotification(
                                                    id,
                                                    session.getTelephone()
                                            );

                                    if (supprimee) {

                                        Toast.makeText(
                                                NotificationsActivity.this,
                                                "Notification supprimée",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                        afficherNotifications();

                                    } else {

                                        Toast.makeText(
                                                NotificationsActivity.this,
                                                "Erreur lors de la suppression",
                                                Toast.LENGTH_SHORT
                                        ).show();
                                    }
                                }
                        )

                        .setNegativeButton("Annuler", null)

                        .show();

                return true;
            });

            popupMenu.show();

            return true;
        });
        layoutNotifications.addView(carte);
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
        if (layoutNotifications != null) {
            afficherNotifications();
        }
    }
}