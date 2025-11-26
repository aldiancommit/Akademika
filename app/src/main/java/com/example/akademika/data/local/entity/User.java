package com.example.akademika.data.local.entity;

import com.google.gson.annotations.SerializedName;

public class User {

    // 1. UBAH KE STRING (Penyebab utama Error 400 jika masih int)
    @SerializedName("id")
    private String id;

    @SerializedName("username")
    private String username;

    @SerializedName("password")
    private String password;

    public User() {}

    // Constructor untuk Register (Hanya Username & Password)
    // ID dibiarkan null
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter Setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; } // Parameter String

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}