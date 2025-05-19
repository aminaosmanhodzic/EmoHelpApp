package com.example.emohelp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PacijentAdapter extends RecyclerView.Adapter<PacijentAdapter.ViewHolder> {

    public interface OnPacijentClickListener {
        void onPacijentMenuClick(Pacijent pacijent, View anchorView);
    }

    private List<Pacijent> pacijentList;
    private Context context;
    private OnPacijentClickListener listener;

    public PacijentAdapter(List<Pacijent> pacijentList, Context context, OnPacijentClickListener listener) {
        this.pacijentList = pacijentList;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PacijentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pacijent, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PacijentAdapter.ViewHolder holder, int position) {
        Pacijent pacijent = pacijentList.get(position);
        holder.imePrezimeTextView.setText(pacijent.getIme() + " " + pacijent.getPrezime());
        holder.emailTextView.setText(pacijent.getEmail());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPacijentMenuClick(pacijent, holder.itemView);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pacijentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView imePrezimeTextView, emailTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imePrezimeTextView = itemView.findViewById(R.id.imePrezimeTextView);
            emailTextView = itemView.findViewById(R.id.emailTextView);
        }
    }
}