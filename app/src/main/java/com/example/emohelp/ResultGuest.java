package com.example.emohelp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultGuest extends AppCompatActivity {

    private TextView resultText;
    private Button actionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.result_guest);

        resultText = findViewById(R.id.resultText);
        actionButton = findViewById(R.id.actionButton);

        Intent intent = getIntent();
        String message = intent.getStringExtra("result_message");

        resultText.setText(message);

        if (message.contains("Preporucujemo")) {
            actionButton.setText("Registracija");
            actionButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    Intent registrationIntent = new Intent(ResultGuest.this, Registration.class);
                    startActivity(registrationIntent);
                }
            });
        } else {

            actionButton.setText("Back");
            actionButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    onBackPressed();
                }
            });
        }
    }
}
