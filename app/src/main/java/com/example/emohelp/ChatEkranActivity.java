package com.example.emohelp;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ChatEkranActivity extends AppCompatActivity {

    private TextView chatView;
    private EditText userInput;
    private Button sendButton, backButton;
    private int chatStep = 0;

    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        chatView = findViewById(R.id.chatView);
        userInput = findViewById(R.id.userInput);
        sendButton = findViewById(R.id.sendButton);
        backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> onBackPressed());

        chatView.setText("Zdravo, hvala Vam što ste nam se javili. Kako Vam možemo pomoći?");

        sendButton.setOnClickListener(v -> {
            String userMessage = userInput.getText().toString().trim();
            if (userMessage.isEmpty()) return;

            String currentChat = chatView.getText().toString();
            chatView.setText(currentChat + "\n\nJa: " + userMessage);
            userInput.setText("");
            sendButton.setEnabled(false);

            handler.postDelayed(() -> {
                String updatedChat = chatView.getText().toString();
                String botMessage;

                switch (chatStep) {
                    case 0:
                        botMessage = "Psiholog je trenutno na godišnjem odmoru, stoga ćemo Vas zamoliti za strpljenje.";
                        break;
                    case 1:
                        botMessage = "Ostavite nam svoj broj mobitela kako bismo Vas mogli kontaktirati.";
                        break;
                    case 2:
                        botMessage = "Ukoliko Vas ne nazovemo, javite nam se sljedeće sedmice.";
                        break;
                    default:
                        botMessage = "Lijep pozdrav!";
                        break;
                }

                chatView.setText(updatedChat + "\n\nOdgovor: " + botMessage);
                sendButton.setEnabled(true);
                chatStep++;
            }, 2500);
        });
    }
}
