package com.pocketpal.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions",
    foreignKeys = @ForeignKey(entity = User.class,
        parentColumns = "id",
        childColumns = "userId",
        onDelete = ForeignKey.CASCADE))
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;

    public double amount;

    // "income" or "expense"
    public String type;

    // e.g. "Food", "Transport", etc.
    public String category;

    public String description;

    // stored as "yyyy-MM-dd"
    public String date;

    // path to receipt image (nullable)
    public String receiptImagePath;

    // timestamp for ordering
    public long createdAt;

    public Transaction() {}

    public Transaction(int userId, double amount, String type, String category,
                       String description, String date) {
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.date = date;
        this.createdAt = System.currentTimeMillis();
    }
}
