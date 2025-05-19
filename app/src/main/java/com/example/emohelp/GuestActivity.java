package com.example.emohelp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

public class GuestActivity extends AppCompatActivity {

    private RadioGroup q1Group, q2Group, q3Group, q4Group, q5Group;
    private Button submitQuiz, backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest);

        q1Group = findViewById(R.id.q1Group);
        q2Group = findViewById(R.id.q2Group);
        q3Group = findViewById(R.id.q3Group);
        q4Group = findViewById(R.id.q4Group);
        q5Group = findViewById(R.id.q5Group);
        submitQuiz = findViewById(R.id.submitQuiz);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        submitQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateResult();
            }
        });
    }

    private void calculateResult() {
        int positiveAnswers = 0;

        if (isYesSelected(q1Group)) positiveAnswers++;
        if (isYesSelected(q2Group)) positiveAnswers++;
        if (isYesSelected(q3Group)) positiveAnswers++;
        if (isYesSelected(q4Group)) positiveAnswers++;
        if (isYesSelected(q5Group)) positiveAnswers++;

        String resultMessage;

        // ako su 3 i vise poz odg, preporuka, ako je manje, ne treba pomoc
        if (positiveAnswers >= 3) {
            resultMessage = "Preporucujemo da se registrujete i razgovarate s psihologom.";
        } else {
            resultMessage = "Drago nam je da ste dobro, pomoc Vam nije potrebna.";
        }

        Intent intent = new Intent(GuestActivity.this, ResultGuest.class);
        intent.putExtra("result_message", resultMessage);
        startActivity(intent);
    }
    private boolean isYesSelected(RadioGroup group) {
        int selectedId = group.getCheckedRadioButtonId();
        if (selectedId != -1) {
            RadioButton selectedButton = findViewById(selectedId);
            return selectedButton.getText().toString().equalsIgnoreCase("Da");
        }
        return false;
    }
}
