package dev.bloks.beautiful_day_counter.ui;

/**
 * Minecraft-free decisions for the day toast: title text, lifetime, and the one-at-a-time guard.
 */
public final class ToastTiming {
  public static final long DISPLAY_MS = 5000L;

  private ToastTiming() {}

  /** Toast title: the label, a single space, then the day number. */
  public static String title(String label, long day) {
    return label + " " + day;
  }

  /** True once the toast has been visible for at least {@code displayMs}. */
  public static boolean isExpired(long elapsedMs, long displayMs) {
    return elapsedMs >= displayMs;
  }

  /** A new toast may be queued only when none is currently active. */
  public static boolean mayShow(boolean toastActive) {
    return !toastActive;
  }
}
