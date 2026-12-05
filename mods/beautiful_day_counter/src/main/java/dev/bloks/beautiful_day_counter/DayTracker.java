package dev.bloks.beautiful_day_counter;

/**
 * Tracks the last observed day and decides when a change should be broadcast. Free of Minecraft
 * types so it can be unit tested directly.
 */
public final class DayTracker {
  private static final long UNSET = -1L;

  private long lastDay = UNSET;

  /**
   * Records the current day.
   *
   * @param currentDay the day number for the current tick
   * @return true if the day differs from the last observed one and a previous day had been observed
   *     (any change, including a decrease from {@code /time set}, counts)
   */
  public boolean update(long currentDay) {
    boolean broadcast = lastDay != UNSET && currentDay != lastDay;
    lastDay = currentDay;
    return broadcast;
  }

  /** Returns the last observed day, or -1 if none has been observed yet. */
  public long lastDay() {
    return lastDay;
  }
}
