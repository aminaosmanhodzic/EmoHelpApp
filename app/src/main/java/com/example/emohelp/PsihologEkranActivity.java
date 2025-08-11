package com.example.emohelp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class PsihologEkranActivity extends AppCompatActivity {

    private RecyclerView listaPacijenata;
    private PacijentAdapter pacijentAdapter;
    private List<Pacijent> pacijentList = new ArrayList<>();
    private List<Pacijent> sviPacijenti = new ArrayList<>();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private EditText searchEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_psiholog);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        listaPacijenata = findViewById(R.id.listaPacijenata);
        searchEditText = findViewById(R.id.searchEditText);

        pacijentAdapter = new PacijentAdapter(pacijentList, this, this::showPopupMenu);
        listaPacijenata.setLayoutManager(new LinearLayoutManager(this));
        listaPacijenata.setAdapter(pacijentAdapter);

        loadPatients();

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrirajPacijente(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        Button logoutButton = findViewById(R.id.odjava);
        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, HomePage.class));
            finish();
        });
    }

    private void loadPatients() {
        db.collection("Users").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                sviPacijenti.clear();
                task.getResult().forEach(document -> {
                    String ime = document.getString("ime");
                    String prezime = document.getString("prezime");
                    String email = document.getString("email");

                    if (email != null && !email.equals(FirebaseAuth.getInstance().getCurrentUser().getEmail())) {
                        sviPacijenti.add(new Pacijent(ime, prezime, email));
                    }
                });

                pacijentList.clear();
                pacijentList.addAll(sviPacijenti);
                pacijentAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Greška pri učitavanju", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filtrirajPacijente(String query) {
        List<Pacijent> filtrirani = new ArrayList<>();

        if (query.isEmpty()) {
            pacijentList.clear();
            pacijentList.addAll(sviPacijenti);
        } else {
            for (Pacijent p : sviPacijenti) {
                String ime = p.getIme().toLowerCase();
                if (ime.startsWith(query.toLowerCase())) {
                    filtrirani.add(p);
                }
            }
            pacijentList.clear();
            pacijentList.addAll(filtrirani);
        }

        pacijentAdapter.notifyDataSetChanged();
    }

    private void showPopupMenu(Pacijent pacijent, View anchorView) {
        PopupMenu popupMenu = new PopupMenu(this, anchorView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_psiholog, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_view) {
                showPatientDetails(pacijent);
                return true;
            } else if (id == R.id.action_dnevnik) {
                showDnevnik(pacijent);
                return true;
            } else if (id == R.id.action_chat) {
                openChatWithPacijent(pacijent);
                return true;
            } else if (id == R.id.action_delete) {
                confirmDeletePacijent(pacijent);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }
    private void openChatWithPacijent(Pacijent pacijent) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("pacijentEmail", pacijent.getEmail());
        intent.putExtra("pacijentIme", pacijent.getIme() + " " + pacijent.getPrezime());
        startActivity(intent);
    }

    private void showPatientDetails(Pacijent pacijent) {
        db.collection("Users")
                .whereEqualTo("email", pacijent.getEmail())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot doc = queryDocumentSnapshots.getDocuments().get(0);

                        String ime = doc.getString("ime");
                        String prezime = doc.getString("prezime");
                        String email = doc.getString("email");
                        String grad = doc.getString("grad");
                        String telefon = doc.getString("telefon");
                        String biografija = doc.getString("biografija");

                        StringBuilder detalji = new StringBuilder();
                        detalji.append("Ime: ").append(ime != null ? ime : "N/A").append("\n");
                        detalji.append("Prezime: ").append(prezime != null ? prezime : "N/A").append("\n");
                        detalji.append("Email: ").append(email != null ? email : "N/A").append("\n");

                        if (grad != null && !grad.trim().isEmpty()) {
                            detalji.append("Grad: ").append(grad).append("\n");
                        }

                        if (telefon != null && !telefon.trim().isEmpty()) {
                            detalji.append("Telefon: ").append(telefon).append("\n");
                        }

                        if (biografija != null && !biografija.trim().isEmpty()) {
                            detalji.append("\nBiografija:\n").append(biografija).append("\n");
                        }

                        new androidx.appcompat.app.AlertDialog.Builder(this)
                                .setTitle("Detalji pacijenta")
                                .setMessage(detalji.toString())
                                .setPositiveButton("OK", null)
                                .show();
                    } else {
                        Toast.makeText(this, "Nema dodatnih podataka za pacijenta", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Greska", Toast.LENGTH_SHORT).show();
                });
    }

    private void showDnevnik(Pacijent pacijent) {
        db.collection("dnevnik")
                .whereEqualTo("email", pacijent.getEmail())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        List<DocumentSnapshot> docs = new ArrayList<>(queryDocumentSnapshots.getDocuments());

                        // Lokalno sortiranje po "vrijeme" polju - rastuće (starije prve)
                        docs.sort((d1, d2) -> {
                            com.google.firebase.Timestamp t1 = d1.getTimestamp("vrijeme");
                            com.google.firebase.Timestamp t2 = d2.getTimestamp("vrijeme");
                            if (t1 == null && t2 == null) return 0;
                            if (t1 == null) return 1; // ako nema vremena, ide na kraj
                            if (t2 == null) return -1;
                            return t1.toDate().compareTo(t2.toDate());
                        });

                        StringBuilder dnevnikText = new StringBuilder();
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault());

                        for (DocumentSnapshot doc : docs) {
                            String tekst = doc.getString("tekst");
                            String emailAutora = doc.getString("email");
                            com.google.firebase.Timestamp vrijeme = doc.getTimestamp("vrijeme");

                            String datumIVreme = "Nepoznato vrijeme";
                            if (vrijeme != null) {
                                datumIVreme = sdf.format(vrijeme.toDate());
                            }

                            if (tekst != null && emailAutora != null) {
                                dnevnikText.append("Email autora: ").append(emailAutora).append("\n")
                                        .append("Vrijeme unosa: ").append(datumIVreme).append("\n")
                                        .append("Tekst: ").append(tekst).append("\n\n");
                            }
                        }

                        new androidx.appcompat.app.AlertDialog.Builder(this)
                                .setTitle("Dnevnik od " + pacijent.getIme() + " " + pacijent.getPrezime())
                                .setMessage(dnevnikText.toString())
                                .setPositiveButton("Zatvori", null)
                                .show();
                    } else {
                        Toast.makeText(this, "Nema unosa u dnevniku", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Greška: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    android.util.Log.e("Firestore", "Greška pri čitanju dnevnika", e);
                });
    }


    private void confirmDeletePacijent(Pacijent pacijent) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Potvrdi brisanje pacijenta")
                .setMessage("Da li ste sigurni da zelite obrisati pacijenta: " + pacijent.getIme() + " " + pacijent.getPrezime() + "?")
                .setPositiveButton("Da", (dialog, which) -> deletePacijent(pacijent))
                .setNegativeButton("Ne", null)
                .show();
    }

    private void deletePacijent(Pacijent pacijent) {
        db.collection("Users").whereEqualTo("email", pacijent.getEmail()).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    queryDocumentSnapshots.forEach(doc -> {
                        db.collection("Users").document(doc.getId()).delete();
                    });
                    pacijentList.remove(pacijent);
                    sviPacijenti.remove(pacijent);
                    pacijentAdapter.notifyDataSetChanged();
                    Toast.makeText(this, "Pacijent je obrisan!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Greska: ", Toast.LENGTH_SHORT).show());
    }
}
