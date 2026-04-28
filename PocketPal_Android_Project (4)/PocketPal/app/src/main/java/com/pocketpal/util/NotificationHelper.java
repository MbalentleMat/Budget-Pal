package com.pocketpal.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.pocketpal.MainActivity;
import com.pocketpal.R;

public class NotificationHelper {

    private static final String CHANNEL_ID_BUDGET = "budget_alerts";
    private static final String CHANNEL_ID_GOALS  = "goal_updates";
    private static final int    NOTIF_BUDGET_WARN  = 1001;
    private static final int    NOTIF_BUDGET_OVER  = 1002;
    private static final int    NOTIF_GOAL_DONE    = 1003;

    private final Context context;
    private final NotificationManager manager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createChannels();
    }

    private void createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel budgetChannel = new NotificationChannel(
                CHANNEL_ID_BUDGET,
                "Budget Alerts",
                NotificationManager.IMPORTANCE_HIGH
            );
            budgetChannel.setDescription("Alerts when you approach or exceed your budget");

            NotificationChannel goalChannel = new NotificationChannel(
                CHANNEL_ID_GOALS,
                "Goal Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            goalChannel.setDescription("Updates on your savings goal progress");

            manager.createNotificationChannel(budgetChannel);
            manager.createNotificationChannel(goalChannel);
        }
    }

    private PendingIntent getMainIntent() {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public void showBudgetWarning(double spent, double budget) {
        int pct = (int) ((spent / budget) * 100);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_BUDGET)
            .setSmallIcon(R.drawable.ic_wallet)
            .setContentTitle("Budget Warning — " + pct + "% used")
            .setContentText(String.format("You've spent R %.2f of your R %.2f monthly budget.", spent, budget))
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(String.format("You've spent R %.2f of your R %.2f monthly budget. Slow down to stay on track!", spent, budget)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true);
        manager.notify(NOTIF_BUDGET_WARN, builder.build());
    }

    public void showBudgetExceeded(double spent, double budget) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_BUDGET)
            .setSmallIcon(R.drawable.ic_wallet)
            .setContentTitle("⚠️ Budget Exceeded!")
            .setContentText(String.format("You've spent R %.2f — R %.2f over your budget!", spent, spent - budget))
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(String.format("You've spent R %.2f, which is R %.2f over your monthly budget of R %.2f.", spent, spent - budget, budget)))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true);
        manager.notify(NOTIF_BUDGET_OVER, builder.build());
    }

    public void showGoalCompleted(String goalName) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_GOALS)
            .setSmallIcon(R.drawable.ic_goal)
            .setContentTitle("🎉 Goal Reached!")
            .setContentText("Congratulations! You've reached your \"" + goalName + "\" savings goal.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(getMainIntent())
            .setAutoCancel(true);
        manager.notify(NOTIF_GOAL_DONE, builder.build());
    }
}
