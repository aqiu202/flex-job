package com.github.aqiu202.sched.client.anno;

import jakarta.annotation.Nonnull;

public class ScheduledAnnotationEntry {
    private final ScheduledJob scheduledJob;

    public ScheduledAnnotationEntry(@Nonnull ScheduledJob scheduledJob) {
        this.scheduledJob = scheduledJob;
    }

    @Nonnull
    public ScheduledJob getScheduledJob() {
        return scheduledJob;
    }

}
