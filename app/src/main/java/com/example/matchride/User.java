package com.example.matchride;

public class User {
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String favoriteTeam;

    // בנאי ריק — חובה כדי ש-Firestore יוכל להמיר מסמך לאובייקט User
    public User() {
    }

    public User(String uid, String name, String email, String phone, String favoriteTeam) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.favoriteTeam = favoriteTeam;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getFavoriteTeam() {
        return favoriteTeam;
    }

    public void setFavoriteTeam(String favoriteTeam) {
        this.favoriteTeam = favoriteTeam;
    }
}