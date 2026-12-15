package utility;

/**
 * Shared log for worker threads.
 * StringBuffer is synchronized (thread-safe). StringBuilder is faster but not.
 */
public class AppLog {

    private static final StringBuffer BUFFER = new StringBuffer();

    private AppLog() {
    }

    public static synchronized void info(String message) {
        BUFFER.append('[').append(Thread.currentThread().getName()).append("] ")
                .append(message).append('\n');
    }

    public static String snapshot() {
        return BUFFER.toString();
    }

    public static void clear() {
        BUFFER.setLength(0);
    }
}
