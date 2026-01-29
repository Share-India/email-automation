package com.automation.email.service;

import com.automation.email.config.Config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SchedulerService {

    public interface Task {
        void run();
    }

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private static final String LAST_RUN_FILE = "last_run.txt";

    public void start(Task task) {
        // Check every minute to ensure we hit the 10:00 AM mark accurately
        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkAndRun(task);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 1, TimeUnit.MINUTES);
        System.out.println("Scheduler started. Checking date and time conditions...");
    }

    private void checkAndRun(Task task) {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        // Get configured time (default 10:00)
        int targetHour = Integer.parseInt(Config.get("schedule.hour"));
        int targetMinute = Integer.parseInt(Config.get("schedule.minute"));

        // 1. Check persistent lock file to prevent duplicates on restart
        if (hasRunForDate(today)) {
            return;
        }

        // Check if it is the 1st day of the month
        if (today.getDayOfMonth() == 1) {
            // Check if current time is at or after the target time
            if (now.getHour() > targetHour || (now.getHour() == targetHour && now.getMinute() >= targetMinute)) {
                System.out.println("Conditions met: 1st of month and time >= " + targetHour + ":" + targetMinute
                        + ". Starting task.");

                try {
                    task.run();
                    // Only mark complete if successful to allow retry on critical failure (like DB
                    // down)
                    markRunComplete(today);
                } catch (Exception e) {
                    System.err.println("Task execution encountered an error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    private boolean hasRunForDate(LocalDate today) {
        try {
            Path path = Paths.get(LAST_RUN_FILE);
            if (Files.exists(path)) {
                String content = Files.readString(path).trim();
                return content.equals(today.toString());
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not read last_run file: " + e.getMessage());
        }
        return false;
    }

    private void markRunComplete(LocalDate today) {
        try {
            Files.writeString(Paths.get(LAST_RUN_FILE), today.toString());
            System.out.println("Recorded successful run date to " + LAST_RUN_FILE);
        } catch (IOException e) {
            System.err.println("Warning: Could not write to last_run file: " + e.getMessage());
        }
    }
}
