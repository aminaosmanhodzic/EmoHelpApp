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

public class LoginActivity extends AppCompatActivity {

    private EditText emailText, passwordText;
    private Button loginButton, backButton;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_form);

        emailText = findViewById(R.id.email1Text);
        passwordText = findViewById(R.id.editTextTextPassword);
        loginButton = findViewById(R.id.button);
        backButton = findViewById(R.id.backButton1);

        mAuth = FirebaseAuth.getInstance();

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void loginUser() {
        String email = emailText.getText().toString().trim();
        String password = passwordText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Molimo unesite sve podatke.", Toast.LENGTH_SHORT).show();
            return;
        }


        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            if ("psiholog.1@gmail.com".equalsIgnoreCase(user.getEmail())) {
                                startActivity(new Intent(LoginActivity.this, PsihologEkranActivity.class));
                            } else {
                                startActivity(new Intent(LoginActivity.this, PacijentEkranActivity.class));
                            }
                            finish();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "Unijeli ste pogresne podatke.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
