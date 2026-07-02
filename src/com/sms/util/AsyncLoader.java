package com.sms.util;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Runs background tasks on a worker thread and delivers results on the EDT.
 * Surfaces failures instead of silently swallowing them.
 */
public final class AsyncLoader {

    private AsyncLoader() {}

    public static <T> void run(Component parent, Callable<T> task, Consumer<T> onSuccess) {
        run(parent, task, onSuccess, null);
    }

    public static <T> void run(Component parent, Callable<T> task, Consumer<T> onSuccess, Consumer<Exception> onError) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override protected void done() {
                try {
                    T result = get();
                    if (onSuccess != null) onSuccess.accept(result);
                } catch (Exception ex) {
                    Exception cause = unwrap(ex);
                    AppLogger.error("Background task failed", cause);
                    if (onError != null) {
                        onError.accept(cause);
                    } else {
                        showError(parent, cause);
                    }
                }
            }
        }.execute();
    }

    public static void showError(Component parent, Exception ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred.";
        Window window = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        JOptionPane.showMessageDialog(window, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static Exception unwrap(Exception ex) {
        if (ex instanceof java.util.concurrent.ExecutionException && ex.getCause() instanceof Exception e) {
            return e;
        }
        return ex;
    }
}
