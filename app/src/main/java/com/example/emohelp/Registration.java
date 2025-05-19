package com.example.emohelp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Registration extends AppCompatActivity {

    private EditText imeText, prezimeText, emailText, passwordText;
    private Button registrationButton, buttonBack;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registration);

        imeText = findViewById(R.id.imeText);
        prezimeText = findViewById(R.id.prezimeText);
        emailText = findViewById(R.id.email1Text);
        passwordText = findViewById(R.id.passwordText);
        registrationButton = findViewById(R.id.registrationButton);
        buttonBack = findViewById(R.id.buttonBack);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        registrationButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(Registration.this, HomePage.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void registerUser() {
        String ime = imeText.getText().toString().trim();
        String prezime = prezimeText.getText().toString().trim();
        String email = emailText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();

        if (ime.isEmpty() || prezime.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Molimo popunite sva polja.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password mora imati najmanje 6 karaktera!", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {

                            Map<String, Object> user = new HashMap<>();
                            user.put("ime", ime);
                            user.put("prezime", prezime);
                            user.put("email", email);

                            db.collection("Users").document(firebaseUser.getUid())
                                    .set(user)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(Registration.this, "Registracija uspjesna!", Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(Registration.this, LoginActivity.class);
                                        startActivity(intent);
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(Registration.this, "Greska", Toast.LENGTH_SHORT).show();
                                    });
                        }
                    } else {
                        Toast.makeText(Registration.this, "Greska s emailom: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
