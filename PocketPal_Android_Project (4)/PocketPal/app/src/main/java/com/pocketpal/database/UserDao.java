package com.pocketpal.database;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.pocketpal.model.User;

@Dao
public interface UserDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(User user);

    @Update
    void update(User user);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User findByUsername(String username);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    LiveData<User> getUserById(int id);

    @Query("SELECT * FROM users WHERE username = :username AND passwordHash = :hash LIMIT 1")
    User login(String username, String hash);

    @Query("SELECT COUNT(*) FROM users WHERE username = :username")
    int usernameExists(String username);

    @Query("UPDATE users SET monthlyBudget = :budget WHERE id = :userId")
    void updateBudget(int userId, double budget);
}
