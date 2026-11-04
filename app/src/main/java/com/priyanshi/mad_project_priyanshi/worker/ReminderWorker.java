package com.priyanshi.mad_project_priyanshi.worker;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.priyanshi.mad_project_priyanshi.MainActivity;
import com.priyanshi.mad_project_priyanshi.R;
import com.priyanshi.mad_project_priyanshi.data.AppDatabase;
import com.priyanshi.mad_project_priyanshi.data.Decision;

import java.util.List;

public class ReminderWorker extends Worker {

    private static final String CHANNEL_ID = "review_reminders";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();

        List<Decision> pending = AppDatabase.getInstance(context).decisionDao().getPending();
        long now = System.currentTimeMillis();
        int due = 0;
        for (Decision d : pending) {
            if (d.reviewDate <= now) {
                due++;
            }
        }

        if (due == 0) {
            return Result.success();
        }

        createChannel(context);

        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return Result.success();
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String text = due == 1
                ? "1 decision is ready for review."
                : due + " decisions are ready for review.";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_journal)
                .setContentTitle("Time to review")
                .setContentText(text)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(context).notify(1, builder.build());
        return Result.success();
    }

    private void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Review reminders", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Reminds you when a decision is ready for review");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }
}