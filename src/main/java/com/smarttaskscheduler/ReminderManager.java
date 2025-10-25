package com.smarttaskscheduler;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ReminderManager {
    private Timer timer = new Timer(true);
    private Map<String, TimerTask> scheduled = new ConcurrentHashMap<>();

    public void scheduleReminder(Task task, Runnable onReminder) {
        // cancel existing
        cancelReminder(task.getId());
        if (task.getDeadline() == null) return;
        LocalDateTime now = LocalDateTime.now();
        if (task.getDeadline().isBefore(now)) return;

        long delay = Duration.between(now, task.getDeadline()).toMillis();
        TimerTask tt = new TimerTask() {
            @Override
            public void run() {
                onReminder.run();
                scheduled.remove(task.getId());
            }
        };
        timer.schedule(tt, delay);
        scheduled.put(task.getId(), tt);
    }

    public void cancelReminder(String taskId) {
        TimerTask t = scheduled.remove(taskId);
        if (t != null) t.cancel();
    }

    public void stopAll() {
        timer.cancel();
        scheduled.clear();
    }
}
