package com.pocketpal.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "savings_goals",
    foreignKeys = @ForeignKey(entity = User.class,
        parentColumns = "id",
        childColumns = "userId",
        onDelete = ForeignKey.CASCADE))
public class SavingsGoal {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;

    public String goalName;

    public double targetAmount;

    public double currentAmount;

    // stored as "yyyy-MM-dd"
    public String targetDate;

    // "active" or "completed"
    public String status;

    public long createdAt;

    public SavingsGoal() {}

    public SavingsGoal(int userId, String goalName, double targetAmount,
                       double currentAmount, String targetDate) {
        this.userId = userId;
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.targetDate = targetDate;
        this.status = "active";
        this.createdAt = System.currentTimeMillis();
    }

    public int getProgressPercent() {
        if (targetAmount <= 0) return 0;
        int pct = (int) ((currentAmount / targetAmount) * 100);
        return Math.min(pct, 100);
    }
}
