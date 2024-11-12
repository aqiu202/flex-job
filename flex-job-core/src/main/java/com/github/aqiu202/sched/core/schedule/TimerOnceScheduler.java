package com.github.aqiu202.sched.core.schedule;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

public class TimerOnceScheduler extends AbstractOnceScheduler {

    private Timer timer;

    private ScheduleTimerTask task;

    public TimerOnceScheduler() {
        this(new Timer());
    }

    public TimerOnceScheduler(Timer timer) {
        this.timer = timer;
    }

    @Override
    public void schedule(Runnable runnable, long delay, TimeUnit timeUnit) {
        ScheduleTimerTask task = new ScheduleTimerTask(runnable);
        this.timer.schedule(task, timeUnit.toMillis(delay));
        this.task = task;
    }

    @Override
    public void pause() {
        this.paused = true;
        this.cancel(true);
    }

    @Override
    public void resume() {
        this.paused = false;
        this.timer = new Timer();
    }

    @Override
    public void cancel(boolean forceCancel) {
        this.timer.cancel();
        if (forceCancel) {
            if (this.task != null) {
                this.task.cancel();
            }
        }
    }

    private static class ScheduleTimerTask extends TimerTask {

        private final Runnable runnable;

        ScheduleTimerTask(Runnable runnable) {
            this.runnable = runnable;
        }

        @Override
        public void run() {
            this.runnable.run();
        }
    }
}
