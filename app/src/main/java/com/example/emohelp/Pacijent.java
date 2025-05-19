package com.example.emohelp;

public class Pacijent {
    private String id;
    private String ime;
    private String prezime;
    private String email;

    // Prazan konstruktor potreban za Firestore
    public Pacijent() {}

    public Pacijent(String ime, String prezime, String email) {
        this.ime = ime;
        this.prezime = prezime;
        this.email = email;
    }

    // Getter i setter za ID
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    // Getter za ime, prezime i email
    public String getIme() { return ime; }
    public String getPrezime() { return prezime; }
    public String getEmail() { return email; }

    // Getter za ID korisnika
    public String getUserId() {
        return id;
    }

    // Setter za ID
    public void setUserId(String id) {
        this.id = id;
    }
}
