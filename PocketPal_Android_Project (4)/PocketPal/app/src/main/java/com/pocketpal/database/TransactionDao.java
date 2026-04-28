package com.pocketpal.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.pocketpal.model.Transaction;
import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    long insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY date DESC, createdAt DESC")
    LiveData<List<Transaction>> getAllByUser(int userId);

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY date DESC, createdAt DESC LIMIT :limit")
    LiveData<List<Transaction>> getRecentByUser(int userId, int limit);

    @Query("SELECT * FROM transactions WHERE userId = :userId AND date BETWEEN :start AND :end ORDER BY date DESC")
    LiveData<List<Transaction>> getByDateRange(int userId, String start, String end);

    @Query("SELECT * FROM transactions WHERE userId = :userId AND category = :category ORDER BY date DESC")
    LiveData<List<Transaction>> getByCategory(int userId, String category);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND type = 'income'")
    LiveData<Double> getTotalIncome(int userId);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND type = 'expense'")
    LiveData<Double> getTotalExpense(int userId);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND type = 'income' AND date BETWEEN :start AND :end")
    double getIncomeForPeriod(int userId, String start, String end);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND type = 'expense' AND date BETWEEN :start AND :end")
    double getExpenseForPeriod(int userId, String start, String end);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND type = 'expense' AND date BETWEEN :start AND :end AND category = :category")
    double getExpenseForCategory(int userId, String start, String end, String category);

    @Query("SELECT DISTINCT category FROM transactions WHERE userId = :userId AND type = 'expense'")
    List<String> getUsedCategories(int userId);

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    Transaction getById(int id);
}
