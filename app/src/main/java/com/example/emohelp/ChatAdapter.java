package com.example.emohelp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<MessageModel> messageList;
    private String currentUserEmail;

    public ChatAdapter(List<MessageModel> messageList, String currentUserEmail) {
        this.messageList = messageList;
        this.currentUserEmail = currentUserEmail;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chat_item, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        MessageModel message = messageList.get(position);

        if (message.getSender().equals(currentUserEmail)) {
            // Poslana (outgoing) poruka
            holder.messageTextOutgoing.setText(message.getText());
            holder.messageTextOutgoing.setVisibility(View.VISIBLE);

            holder.messageText.setVisibility(View.GONE);
        } else {
            // Primljena (incoming) poruka
            holder.messageText.setText(message.getText());
            holder.messageText.setVisibility(View.VISIBLE);

            holder.messageTextOutgoing.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView messageText;           // incoming poruke
        TextView messageTextOutgoing;  // outgoing poruke

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.messageText);
            messageTextOutgoing = itemView.findViewById(R.id.messageTextOutgoing);
        }
    }
}
