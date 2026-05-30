package com.studyplanner.worker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.studyplanner.R;

public class SessionReminderWorker extends Worker {

    public static final String CHANNEL_ID    = "study_session_reminders";
    public static final String KEY_TITLE     = "session_title";
    public static final String KEY_MINUTES   = "minutes_before";

    public SessionReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Data input         = getInputData();
        String title       = input.getString(KEY_TITLE);
        int    minutesBefore = input.getInt(KEY_MINUTES, 15);

        if (title == null) return Result.failure();

        createChannelIfNeeded();
        showNotification(title, minutesBefore);
        return Result.success();
    }

    private void createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    getApplicationContext().getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            ch.setDescription(getApplicationContext().getString(R.string.notif_channel_desc));
            NotificationManager nm = getApplicationContext()
                    .getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    private void showNotification(String sessionTitle, int minutesBefore) {
        Context ctx = getApplicationContext();
        String text = ctx.getString(R.string.notif_text, sessionTitle, minutesBefore);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_schedule)
                .setContentTitle(ctx.getString(R.string.notif_title))
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(ctx)
                    .notify((int) System.currentTimeMillis(), builder.build());
        } catch (SecurityException ignored) {
            // POST_NOTIFICATIONS permission not granted
        }
    }
}
