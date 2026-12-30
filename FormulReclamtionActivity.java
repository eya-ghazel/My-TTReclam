package com.example.myttreclam;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FormulReclamtionActivity extends AppCompatActivity {

    private EditText etNom;
    private EditText etPrenom;
    private EditText etTelephone;
    private EditText etNumeroConcerne;
    private EditText etMessage;

    private Spinner spTypeReclamation;
    private Button btnEnvoyer;
    private DatabaseHelper db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formul_reclamtion);
        db = new DatabaseHelper(this);
        session = new SessionManager(this);
        if (!session.estConnecte()) {
            Intent intent = new Intent(FormulReclamtionActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }
        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etTelephone = findViewById(R.id.etTelephone);
        etNumeroConcerne = findViewById(R.id.etNumeroConcerne);
        etMessage = findViewById(R.id.etMessage);
        spTypeReclamation = findViewById(R.id.spTypeReclamation);
        btnEnvoyer = findViewById(R.id.btnEnvoyer);
        etTelephone.setText(session.getTelephone());
        initialiserSpinner();
        btnEnvoyer.setOnClickListener(v -> envoyerReclamation());
    }
    private void initialiserSpinner() {

        String[] types = {
                "Sélectionner un type",
                "Internet",
                "Téléphonie",
                "Fix",
                "Qualité Réseau",
                "Facturation",
                "Autres"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                R.layout.type_spinner,
                types
        ) {
            @Override
            public View getDropDownView(
                    int position,
                    View convertView,
                    ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                if (position == 0) {view.setVisibility(View.GONE);

                    view.setLayoutParams(new AbsListView.LayoutParams(1, 1));
                } else {
                    view.setVisibility(View.VISIBLE);
                    int hauteur = (int) (55 * getResources().getDisplayMetrics().density);
                    view.setLayoutParams(new AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, hauteur)
                    );
                }

                return view;
            }
        };
        adapter.setDropDownViewResource(R.layout.type_spinner);
        spTypeReclamation.setAdapter(adapter);
        spTypeReclamation.setSelection(0);
        String categorie = getIntent().getStringExtra("categorie");
        if (categorie != null) {
            for (int i = 1; i < types.length; i++) {
                if (types[i].equalsIgnoreCase(categorie)) {
                    spTypeReclamation.setSelection(i);
                    break;
                }}}
    }
    private void envoyerReclamation() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String telephone = etTelephone.getText().toString().trim();
        String numeroConcerne = etNumeroConcerne.getText().toString().trim();
        String message = etMessage.getText().toString().trim();
        int position = spTypeReclamation.getSelectedItemPosition();
        if (nom.isEmpty()) {
            etNom.setError("Veuillez saisir votre nom");
            etNom.requestFocus();
            return;
        }
        if (prenom.isEmpty()) {
            etPrenom.setError("Veuillez saisir votre prénom");
            etPrenom.requestFocus();
            return;
        }
        if (!telephone.matches("[0-9]{8}")) {
            etTelephone.setError(
                    "Le numéro doit contenir 8 chiffres"
            );
            etTelephone.requestFocus();
            return;
        }
        if (position == 0) {
            Toast.makeText(
                    this,
                    "Veuillez sélectionner un type de réclamation",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        if (!numeroConcerne.matches("[0-9]{8}")) {
            etNumeroConcerne.setError(
                    "Le numéro doit contenir 8 chiffres"
            );
            etNumeroConcerne.requestFocus();
            return;
        }
        if (message.isEmpty()) {
            etMessage.setError(
                    "Veuillez décrire votre réclamation"
            );
            etMessage.requestFocus();
            return;
        }
        String type = spTypeReclamation
                .getSelectedItem()
                .toString();
        boolean resultat = db.ajouterReclamation(
                session.getTelephone(),
                nom,
                prenom,
                type,
                telephone,
                numeroConcerne,
                message
        );
        if (resultat) {
            Toast.makeText(
                    this,
                    "Réclamation envoyée avec succès",
                    Toast.LENGTH_LONG
            ).show();
            Intent intent = new Intent(
                    FormulReclamtionActivity.this, AccueilActivity.class);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
        }
    }
}