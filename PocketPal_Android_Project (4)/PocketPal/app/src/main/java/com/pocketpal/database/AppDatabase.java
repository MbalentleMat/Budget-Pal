package com.pocketpal.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.pocketpal.model.SavingsGoal;
import com.pocketpal.model.Transaction;
import com.pocketpal.model.User;

@Database(
    entities = {User.class, Transaction.class, SavingsGoal.class},
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final String DB_NAME = "pocketpal_db";

    public abstract UserDao userDao();
    public abstract TransactionDao transactionDao();
    public abstract SavingsGoalDao savingsGoalDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DB_NAME)
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}
