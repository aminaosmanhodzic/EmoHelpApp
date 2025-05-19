package com.example.emohelp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PomocActivity extends AppCompatActivity {

    private ImageButton endCallButton;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomoc);

        endCallButton = findViewById(R.id.endCallButton);
        endCallButton.setOnClickListener(view -> finish());

        handler.postDelayed(() -> {
            Toast.makeText(PomocActivity.this, "Birani pretplatnik je trenutno nedostupan", Toast.LENGTH_SHORT).show();
            finish();
        }, 5000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
