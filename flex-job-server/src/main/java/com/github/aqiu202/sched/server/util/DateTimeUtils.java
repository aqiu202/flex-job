package com.github.aqiu202.sched.server.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class DateTimeUtils {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String nowString() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

}
