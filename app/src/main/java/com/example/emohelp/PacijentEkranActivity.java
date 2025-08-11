package com.example.emohelp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class PacijentEkranActivity extends AppCompatActivity {

    private FirebaseUser currentUser;
    private ConstraintLayout constraintLayout;
    private int currentBackground = 0;
    private int[] backgrounds = {R.drawable.cvijece1, R.drawable.cvijece, R.drawable.cvijece2, R.drawable.cvijece3, R.drawable.cvijece4, R.drawable.cvijece5,
    R.drawable.cvijece6, R.drawable.cvijece7, R.drawable.cvijece8, R.drawable.cvijece9};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pacijent);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        constraintLayout = findViewById(R.id.constraintLayout);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Welcome, " + currentUser.getEmail());

        Button btnChat = findViewById(R.id.btnChat);
        btnChat.setOnClickListener(v -> {
            Intent chatIntent = new Intent(PacijentEkranActivity.this, ChatActivity.class);
            // POSALJI EMAIL OSOBE S KOJOM PACIJENT ŽELI DA SE DOPISUJE (psihologa)
            chatIntent.putExtra("pacijentEmail", "psiholog@gmail.com");
            startActivity(chatIntent);
        });


        Button dnevnikButton = findViewById(R.id.dnevnikButton);
        dnevnikButton.setOnClickListener(v -> {
            startActivity(new Intent(PacijentEkranActivity.this, DnevnikPregledActivity.class));
        });


        Button urediProfilButton = findViewById(R.id.urediProfilButton);
        urediProfilButton.setOnClickListener(v -> {
            startActivity(new Intent(PacijentEkranActivity.this, UrediProfilActivity.class));
        });


        Button pomocButton = findViewById(R.id.pomocButton);
        pomocButton.setOnClickListener(v -> {
            startActivity(new Intent(PacijentEkranActivity.this, PomocActivity.class));
        });


        Button citatiButton = findViewById(R.id.citatiButton);
        citatiButton.setOnClickListener(v -> {
            startActivity(new Intent(PacijentEkranActivity.this, CitatiActivity.class));
        });


        Button videiButton = findViewById(R.id.videiButton);
        videiButton.setOnClickListener(v -> {
            startActivity(new Intent(PacijentEkranActivity.this, VideiActivity.class));
        });

        Button savjetiButton = findViewById(R.id.savjetiButton);
        savjetiButton.setOnClickListener(view -> {
            startActivity(new Intent(PacijentEkranActivity.this, SavjetiActivity.class));
        });


        Button odjavaButton = findViewById(R.id.odjavaButton);
        odjavaButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(PacijentEkranActivity.this, LoginActivity.class));
            finish();
        });

        Button settingsButton = findViewById(R.id.settingsButton);
        settingsButton.setOnClickListener(v -> changeBackground());
    }

    private void changeBackground() {
        currentBackground = (currentBackground + 1) % backgrounds.length;
        constraintLayout.setBackgroundResource(backgrounds[currentBackground]);
    }
}
