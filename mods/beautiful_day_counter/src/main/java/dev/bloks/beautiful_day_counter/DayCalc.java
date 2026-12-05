package dev.bloks.beautiful_day_counter;

/** Pure day-number math, free of Minecraft types so it can be unit tested directly. */
public final class DayCalc {
  /** Number of game ticks in one Minecraft day. */
  public static final long TICKS_PER_DAY = 24000L;

  private DayCalc() {}

  /**
   * Returns the 1-based day number for the given overworld clock time. Day 1 covers ticks 0..23999,
   * Day 2 covers 24000..47999, and so on.
   *
   * @param timeOfDay overworld clock time in ticks
   * @return the day number
   */
  public static long dayFor(long timeOfDay) {
    return (timeOfDay / TICKS_PER_DAY) + 1L;
  }
}
