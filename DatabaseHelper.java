
package com.example.myttreclam;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "My TTReclam.db";
    private static final int DATABASE_VERSION = 4;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        creerTableUtilisateurs(db);
        creerTableReclamations(db);
        creerTableNotifications(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        creerTableUtilisateurs(db);
        creerTableReclamations(db);
        creerTableNotifications(db);
    }
    private void creerTableUtilisateurs(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS utilisateurs (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nom TEXT, " +
                        "prenom TEXT, " +
                        "numTel TEXT UNIQUE, " +
                        "mdp TEXT)"
        );
    }
    public boolean inscrireUtilisateurs(
            String nom,
            String prenom,
            String numTel,
            String mdp) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("nom", nom);
        values.put("prenom", prenom);
        values.put("numTel", numTel);
        values.put("mdp", mdp);

        long resultat = db.insert("utilisateurs", null, values);

        return resultat != -1;
    }

    public boolean verifierUtilisateur(String numTel, String mdp) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM utilisateurs WHERE numTel = ? AND mdp = ?",
                new String[]{numTel.trim(), mdp}
        );

        boolean existe = cursor.moveToFirst();
        cursor.close();

        return existe;
    }
    public boolean telephoneExiste(String numTel) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM utilisateurs WHERE numTel = ?",
                new String[]{numTel.trim()}
        );

        boolean existe = cursor.moveToFirst();
        cursor.close();

        return existe;
    }
    private void creerTableReclamations(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS reclamations (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "telephoneUtilisateur TEXT, " +
                        "nom TEXT, " +
                        "prenom TEXT, " +
                        "categorie TEXT, " +
                        "telephone TEXT, " +
                        "numeroConcerne TEXT, " +
                        "message TEXT, " +
                        "statut TEXT DEFAULT 'En cours', " +
                        "dateCreation TEXT DEFAULT CURRENT_TIMESTAMP)"
        );
    }

    public boolean ajouterReclamation(
            String telephoneUtilisateur,
            String nom,
            String prenom,
            String categorie,
            String telephone,
            String numeroConcerne,
            String message) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("telephoneUtilisateur", telephoneUtilisateur);
        values.put("nom", nom);
        values.put("prenom", prenom);
        values.put("categorie", categorie);
        values.put("telephone", telephone);
        values.put("numeroConcerne", numeroConcerne);
        values.put("message", message);
        values.put("statut", "En cours");

        try {

            db.beginTransaction();

            long reclamationId = db.insertOrThrow(
                    "reclamations",
                    null,
                    values
            );

            ContentValues notification = new ContentValues();

            notification.put("telephoneUtilisateur", telephoneUtilisateur);
            notification.put("reclamationId", reclamationId);
            notification.put("titre", "Nouvelle réclamation envoyée");
            notification.put(
                    "message",
                    "Votre réclamation " + categorie +
                            " a été envoyée avec succès."
            );
            notification.put("categorie", categorie);
            notification.put("estLue", 0);

            db.insertOrThrow(
                    "notifications",
                    null,
                    notification
            );

            db.setTransactionSuccessful();

            return true;

        } catch (Exception e) {

            android.util.Log.e(
                    "ERREUR_SQLITE",
                    "Erreur lors de l'enregistrement",
                    e
            );

            return false;

        } finally {

            if (db.inTransaction()) {
                db.endTransaction();
            }
        }
    }


    public Cursor getReclamationsRecentes(String telephoneUtilisateur) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM reclamations " +
                        "WHERE telephoneUtilisateur = ? " +
                        "ORDER BY id DESC LIMIT 3",
                new String[]{telephoneUtilisateur}
        );
    }

    public Cursor getToutesReclamations(String telephoneUtilisateur) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM reclamations " +
                        "WHERE telephoneUtilisateur = ? " +
                        "ORDER BY id DESC",
                new String[]{telephoneUtilisateur}
        );
    }

    private void creerTableNotifications(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE IF NOT EXISTS notifications (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "telephoneUtilisateur TEXT NOT NULL, " +
                        "reclamationId INTEGER, " +
                        "titre TEXT NOT NULL, " +
                        "message TEXT NOT NULL, " +
                        "categorie TEXT, " +
                        "dateCreation TEXT DEFAULT CURRENT_TIMESTAMP, " +
                        "estLue INTEGER DEFAULT 0)"
        );
    }
    public boolean ajouterNotification(
            String telephoneUtilisateur,
            long reclamationId,
            String titre,
            String message,
            String categorie) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("telephoneUtilisateur", telephoneUtilisateur);
        values.put("reclamationId", reclamationId);
        values.put("titre", titre);
        values.put("message", message);
        values.put("categorie", categorie);
        values.put("estLue", 0);

        long resultat = db.insert("notifications", null, values);

        return resultat != -1;
    }

    public Cursor getNotifications(String telephoneUtilisateur) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM notifications " +
                        "WHERE telephoneUtilisateur = ? " +
                        "ORDER BY id DESC",
                new String[]{telephoneUtilisateur}
        );
    }

    public int compterNotificationsNonLues(String telephoneUtilisateur) {

        int compteur = 0;

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM notifications " +
                        "WHERE telephoneUtilisateur = ? AND estLue = 0",
                new String[]{telephoneUtilisateur}
        );

        if (cursor.moveToFirst()) {
            compteur = cursor.getInt(0);
        }

        cursor.close();

        return compteur;
    }

    public void marquerNotificationLue(
            int notificationId,
            String telephoneUtilisateur) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("estLue", 1);

        db.update(
                "notifications",
                values,
                "id = ? AND telephoneUtilisateur = ?",
                new String[]{
                        String.valueOf(notificationId),
                        telephoneUtilisateur
                }
        );
    }
    public boolean supprimerNotification(
            int notificationId,
            String telephoneUtilisateur) {

        SQLiteDatabase db = getWritableDatabase();

        int resultat = db.delete(
                "notifications",
                "id = ? AND telephoneUtilisateur = ?",
                new String[]{
                        String.valueOf(notificationId),
                        telephoneUtilisateur
                }
        );

        return resultat > 0;
    }
}
