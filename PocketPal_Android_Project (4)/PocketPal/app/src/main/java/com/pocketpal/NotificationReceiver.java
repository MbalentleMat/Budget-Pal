package com.pocketpal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Receives BOOT_COMPLETED broadcasts to reschedule any pending
 * recurring payment notifications after a device restart.
 */
public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Re-schedule recurring payment reminders after reboot
            // (extend here when recurring payment scheduling is implemented)
        }
    }
}
