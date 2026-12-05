package dev.bloks.beautiful_day_counter.ui;

/** Minecraft-free layout arithmetic for the config screen. */
public final class ConfigLayout {
  public static final int ROW_SPACING = 30;
  public static final int MARGIN = 12;

  private ConfigLayout() {}

  /** Number of rows occupied: one per control that is present (true). */
  public static int rowCount(boolean... present) {
    int rows = 0;
    for (boolean p : present) {
      if (p) {
        rows++;
      }
    }
    return rows;
  }

  public static int contentHeight(int rows) {
    return rows * ROW_SPACING;
  }

  public static int viewport(int screenHeight) {
    return screenHeight - 2 * MARGIN;
  }

  public static boolean fits(int screenHeight, int contentHeight) {
    return contentHeight <= viewport(screenHeight);
  }

  /** Top Y of the first row: centered when content fits, else offset by the scroll amount. */
  public static int startY(int screenHeight, int contentHeight, int scroll) {
    if (fits(screenHeight, contentHeight)) {
      return (screenHeight - contentHeight) / 2;
    }
    return MARGIN - scroll;
  }
}
