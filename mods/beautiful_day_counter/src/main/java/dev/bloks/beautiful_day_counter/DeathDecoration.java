package dev.bloks.beautiful_day_counter;

/** Pure decision and text logic for the death-screen decoration, free of Minecraft types. */
public final class DeathDecoration {
  private DeathDecoration() {}

  /**
   * Picks the day to show: the client-tracked day when set, otherwise one derived from the world
   * clock when a world is available.
   *
   * @param clientDay day tracked by the client state (0 means uninitialized)
   * @param hasWorld whether a client world is loaded
   * @param worldDayTime the world day time in ticks (ignored when no world)
   * @return the resolved day, possibly 0 or less when unknown
   */
  public static long resolveDay(long clientDay, boolean hasWorld, long worldDayTime) {
    if (clientDay <= 0 && hasWorld) {
      return DayCalc.dayFor(worldDayTime);
    }
    return clientDay;
  }

  /**
   * Only hardcore worlds with a known positive day are decorated.
   *
   * @param day resolved day
   * @param hardcore whether the world is hardcore
   * @return true when the score line should be decorated
   */
  public static boolean shouldDecorate(long day, boolean hardcore) {
    return day > 0 && hardcore;
  }

  /**
   * The suffix appended to the death score line.
   *
   * @param label the configured day label
   * @param day resolved day
   * @return the suffix text
   */
  public static String suffix(String label, long day) {
    return " • " + label + " " + Math.max(day, 1L);
  }

  /**
   * The jingle plays at most once per death screen, and only when enabled.
   *
   * @param alreadyPlayed whether it already played for this screen
   * @param clipEnabled whether the user enabled the jingle
   * @return true when it should play now
   */
  public static boolean shouldPlayClip(boolean alreadyPlayed, boolean clipEnabled) {
    return !alreadyPlayed && clipEnabled;
  }
}
