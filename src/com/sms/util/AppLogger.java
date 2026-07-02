package com.sms.util;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Centralized logging for FitFlow Pro. */
public final class AppLogger {

    private static final Logger LOG = Logger.getLogger("FitFlowPro");

    private AppLogger() {}

    public static void info(String message) {
        LOG.log(Level.INFO, message);
    }

    public static void warn(String message) {
        LOG.log(Level.WARNING, message);
    }

    public static void warn(String message, Throwable t) {
        LOG.log(Level.WARNING, message, t);
    }

    public static void error(String message, Throwable t) {
        LOG.log(Level.SEVERE, message, t);
    }
}
