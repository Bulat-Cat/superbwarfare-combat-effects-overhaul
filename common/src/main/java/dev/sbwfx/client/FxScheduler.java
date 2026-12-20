package dev.sbwfx.client;

import java.util.ArrayList;
import java.util.List;

/** Мини-планировщик клиентских отложенных задач (звуки «оседающих» обломков и т.п.). */
public final class FxScheduler {
    private FxScheduler() {}

    private static final class Task {
        int delay;
        final Runnable run;

        Task(int delay, Runnable run) {
            this.delay = delay;
            this.run = run;
        }
    }

    private static final List<Task> TASKS = new ArrayList<>();
    private static final int MAX_TASKS = 192;

    public static void schedule(int delayTicks, Runnable r) {
        if (TASKS.size() >= MAX_TASKS) return;
        TASKS.add(new Task(Math.max(0, delayTicks), r));
    }

    public static void tick() {
        if (TASKS.isEmpty()) return;
        for (int i = TASKS.size() - 1; i >= 0; i--) {
            Task t = TASKS.get(i);
            if (--t.delay <= 0) {
                TASKS.remove(i);
                try {
                    t.run.run();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static void clear() {
        TASKS.clear();
    }
}
