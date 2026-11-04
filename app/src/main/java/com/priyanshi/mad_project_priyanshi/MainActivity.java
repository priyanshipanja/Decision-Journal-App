package com.priyanshi.mad_project_priyanshi;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.priyanshi.mad_project_priyanshi.ui.AddFragment;
import com.priyanshi.mad_project_priyanshi.ui.InsightsFragment;
import com.priyanshi.mad_project_priyanshi.ui.ListFragment;
import com.priyanshi.mad_project_priyanshi.worker.ReminderWorker;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    granted -> checkRemindersNow());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState == null) {
            show(new ListFragment());
        }

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_journal) {
                show(new ListFragment());
                return true;
            } else if (id == R.id.nav_add) {
                show(new AddFragment());
                return true;
            } else if (id == R.id.nav_insights) {
                show(new InsightsFragment());
                return true;
            }
            return false;
        });

        setUpReminders();
    }

    private void setUpReminders() {
        // Repeat the check every 12 hours, even when the app is closed
        PeriodicWorkRequest periodic = new PeriodicWorkRequest.Builder(
                ReminderWorker.class, 12, TimeUnit.HOURS).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "review_reminders", ExistingPeriodicWorkPolicy.KEEP, periodic);

        // Ask for notification permission on Android 13 and newer
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            checkRemindersNow();
        }
    }

    private void checkRemindersNow() {
        // Also check once right now, whenever the app opens
        OneTimeWorkRequest now = new OneTimeWorkRequest.Builder(ReminderWorker.class).build();
        WorkManager.getInstance(this).enqueue(now);
    }

    private void show(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}