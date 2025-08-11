package com.example.emohelp;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DnevnikPregledActivity extends AppCompatActivity {

    private EditText dnevnikEditText;
    private Button spremiDnevnikButton, backButton, prikaziHistorijuButton;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dnevnik);

        dnevnikEditText = findViewById(R.id.dnevnikEditText);
        spremiDnevnikButton = findViewById(R.id.spremiDnevnikButton);
        backButton = findViewById(R.id.backButton);
        prikaziHistorijuButton = findViewById(R.id.historyButton);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        backButton.setOnClickListener(v -> onBackPressed());
        spremiDnevnikButton.setOnClickListener(v -> spremiZapis());
        prikaziHistorijuButton.setOnClickListener(v -> prikaziHistorijuDnevnika());
    }

    private void spremiZapis() {
        String tekst = dnevnikEditText.getText().toString().trim();
        if (TextUtils.isEmpty(tekst)) {
            Toast.makeText(this, "Napišite nešto...", Toast.LENGTH_SHORT).show();
            return;
        }

        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Korisnik nije prijavljen.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        String email = mAuth.getCurrentUser().getEmail();

        if (email == null) {
            Toast.makeText(this, "Greska: Email nije pronadjen.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> unos = new HashMap<>();
        unos.put("tekst", tekst);
        unos.put("vrijeme", Timestamp.now());
        unos.put("korisnikId", userId);
        unos.put("email", email);

        db.collection("dnevnik")
                .add(unos)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Zapisano.", Toast.LENGTH_SHORT).show();
                    dnevnikEditText.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Greska pri spremanju.", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Greska pri spremanju: ", e);
                });
    }

    private void prikaziHistorijuDnevnika() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Korisnik nije prijavljen.", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = mAuth.getCurrentUser().getEmail();
        if (email == null) {
            Toast.makeText(this, "Greska: Email nije pronadjen.", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("dnevnik")
                .whereEqualTo("email", email)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        List<Map<String, Object>> zapisi = new ArrayList<>();

                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Map<String, Object> entry = new HashMap<>();
                            entry.put("tekst", doc.getString("tekst"));
                            entry.put("vrijeme", doc.getTimestamp("vrijeme"));
                            zapisi.add(entry);
                        }

                        // sortiranje hronološki
                        zapisi.sort((a, b) -> {
                            Timestamp t1 = (Timestamp) a.get("vrijeme");
                            Timestamp t2 = (Timestamp) b.get("vrijeme");
                            return t1.toDate().compareTo(t2.toDate());
                        });

                        // Kreiranje prikaza
                        StringBuilder historija = new StringBuilder();
                        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

                        for (Map<String, Object> entry : zapisi) {
                            String tekst = (String) entry.get("tekst");
                            Timestamp timestamp = (Timestamp) entry.get("vrijeme");
                            String datum = timestamp != null ? sdf.format(new Date(timestamp.getSeconds() * 1000)) : "Nepoznat datum";

                            historija.append("🕒 ").append(datum).append("\n")
                                    .append("✍️ ").append(tekst).append("\n\n");
                        }

                        new AlertDialog.Builder(this)
                                .setTitle("Pregled dnevnika")
                                .setMessage(historija.toString())
                                .setPositiveButton("Zatvori", null)
                                .show();
                    } else {
                        Toast.makeText(this, "Nema zapisa u dnevniku.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Greska", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Greska: ", e);
                });
    }
}
