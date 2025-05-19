package com.example.emohelp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class UrediProfilActivity extends AppCompatActivity {

    private TextView imePrezimeTextView;
    private EditText gradEditText, telefonEditText, biografijaEditText;
    private EditText novaLozinkaEditText;
    private Button spremiProfilButton, backButton, promijeniLozinkuButton;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.uredi_profil_activity);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        imePrezimeTextView = findViewById(R.id.imePrezimeTextView);
        gradEditText = findViewById(R.id.gradEditText);
        telefonEditText = findViewById(R.id.telefonEditText);
        biografijaEditText = findViewById(R.id.biografijaEditText);
        novaLozinkaEditText = findViewById(R.id.novaLozinkaEditText);

        spremiProfilButton = findViewById(R.id.spremiProfilButton);
        backButton = findViewById(R.id.backButton);
        promijeniLozinkuButton = findViewById(R.id.promijeniLozinkuButton);

        backButton.setOnClickListener(v -> finish());

        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();

            db.collection("Users").document(uid)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String imePacijenta = documentSnapshot.getString("ime");
                            String prezimePacijenta = documentSnapshot.getString("prezime");

                            imePrezimeTextView.setText("Ime Prezime: " + imePacijenta + " " + prezimePacijenta);

                            if (documentSnapshot.contains("grad")) {
                                gradEditText.setText(documentSnapshot.getString("grad"));
                            }
                            if (documentSnapshot.contains("telefon")) {
                                telefonEditText.setText(documentSnapshot.getString("telefon"));
                            }
                            if (documentSnapshot.contains("biografija")) {
                                biografijaEditText.setText(documentSnapshot.getString("biografija"));
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(UrediProfilActivity.this, "Greška pri preuzimanju podataka", Toast.LENGTH_SHORT).show();
                    });
        }

        spremiProfilButton.setOnClickListener(v -> {
            String grad = gradEditText.getText().toString();
            String telefon = telefonEditText.getText().toString();
            String biografija = biografijaEditText.getText().toString();

            if (mAuth.getCurrentUser() != null) {
                String uid = mAuth.getCurrentUser().getUid();

                db.collection("Users").document(uid)
                        .update("grad", grad, "telefon", telefon, "biografija", biografija)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(UrediProfilActivity.this, "Podaci su uspješno ažurirani", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(UrediProfilActivity.this, "Greška pri spremanju podataka", Toast.LENGTH_SHORT).show();
                        });
            }
        });

        promijeniLozinkuButton.setOnClickListener(v -> {
            String novaLozinka = novaLozinkaEditText.getText().toString().trim();

            if (novaLozinka.length() < 6) {
                Toast.makeText(UrediProfilActivity.this, "Lozinka mora imati najmanje 6 karaktera", Toast.LENGTH_SHORT).show();
                return;
            }

            if (mAuth.getCurrentUser() != null) {
                mAuth.getCurrentUser().updatePassword(novaLozinka)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(UrediProfilActivity.this, "Lozinka je uspješno promijenjena", Toast.LENGTH_SHORT).show();
                            novaLozinkaEditText.setText("");
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(UrediProfilActivity.this, "Greška pri promjeni lozinke: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}
