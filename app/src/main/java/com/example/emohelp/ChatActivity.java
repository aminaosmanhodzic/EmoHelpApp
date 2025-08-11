package com.example.emohelp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText inputMessage;
    private Button sendButton;
    private Button backButton;
    private TextView chatTitle;

    private FirebaseFirestore db;
    private String psihologEmail;
    private String pacijentEmail;
    private ChatAdapter chatAdapter;
    private List<MessageModel> messageList = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        recyclerView = findViewById(R.id.recyclerChat);
        inputMessage = findViewById(R.id.inputMessage);
        sendButton = findViewById(R.id.btnSend);
        backButton = findViewById(R.id.backButton);
        chatTitle = findViewById(R.id.chatTitle);

        db = FirebaseFirestore.getInstance();
        psihologEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        pacijentEmail = getIntent().getStringExtra("pacijentEmail");

        backButton.setOnClickListener(v -> onBackPressed());

        String pacijentIme = getIntent().getStringExtra("pacijentIme");
        if (!TextUtils.isEmpty(pacijentIme)) {
            chatTitle.setText(pacijentIme);
        } else {
            chatTitle.setText("Psiholog");
        }

        if (TextUtils.isEmpty(pacijentEmail)) {
            finish();
            return;
        }

        chatAdapter = new ChatAdapter(messageList, psihologEmail);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(chatAdapter);

        loadMessages();

        sendButton.setOnClickListener(view -> sendMessage());
    }

    private void loadMessages() {
        db.collection("chats")
                .document(getChatId())
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null || querySnapshot == null) return;

                    messageList.clear();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        MessageModel message = doc.toObject(MessageModel.class);
                        if (message != null) {
                            messageList.add(message);
                        }
                    }
                    chatAdapter.notifyDataSetChanged();
                    recyclerView.scrollToPosition(messageList.size() - 1);
                });
    }

    private void sendMessage() {
        String text = inputMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        Map<String, Object> message = new HashMap<>();
        message.put("sender", psihologEmail);
        message.put("receiver", pacijentEmail);
        message.put("text", text);
        message.put("timestamp", System.currentTimeMillis());

        db.collection("chats")
                .document(getChatId())
                .collection("messages")
                .add(message)
                .addOnSuccessListener(documentReference -> inputMessage.setText(""))
                .addOnFailureListener(e -> {
                });
    }

    private String getChatId() {
        return psihologEmail.compareTo(pacijentEmail) < 0
                ? psihologEmail + "_" + pacijentEmail
                : pacijentEmail + "_" + psihologEmail;
    }
}
