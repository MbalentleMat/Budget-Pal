package com.pocketpal.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.pocketpal.model.SavingsGoal;
import java.util.List;

@Dao
public interface SavingsGoalDao {

    @Insert
    long insert(SavingsGoal goal);

    @Update
    void update(SavingsGoal goal);

    @Delete
    void delete(SavingsGoal goal);

    @Query("SELECT * FROM savings_goals WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<SavingsGoal>> getAllByUser(int userId);

    @Query("SELECT * FROM savings_goals WHERE id = :id LIMIT 1")
    SavingsGoal getById(int id);

    @Query("UPDATE savings_goals SET currentAmount = :amount WHERE id = :goalId")
    void updateCurrentAmount(int goalId, double amount);

    @Query("UPDATE savings_goals SET status = 'completed' WHERE id = :goalId")
    void markCompleted(int goalId);
}
