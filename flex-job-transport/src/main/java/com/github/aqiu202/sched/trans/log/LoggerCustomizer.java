package com.github.aqiu202.sched.trans.log;


import io.netty.handler.logging.LogLevel;

public interface LoggerCustomizer {

    LogLevel getLoggerLevel();

    String getLoggerName();
}
