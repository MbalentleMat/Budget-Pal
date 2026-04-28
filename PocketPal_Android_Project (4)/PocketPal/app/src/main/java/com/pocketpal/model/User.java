package com.pocketpal.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username;

    public String passwordHash;

    public double monthlyBudget;

    public long createdAt;

    public User() {}

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.monthlyBudget = 0.0;
        this.createdAt = System.currentTimeMillis();
    }
}
