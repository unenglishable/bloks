package dev.bloks.beautiful_day_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.bloks.beautiful_day_counter.ui.ConfigLayout;
import org.junit.jupiter.api.Test;

class ConfigLayoutTest {
  @Test
  void realScreenIsSixRowsAnd180Pixels() {
    // label, HUD toggle, corner, toast, death clip, save/cancel row
    int rows = ConfigLayout.rowCount(true, true, true, true, true, true);
    assertEquals(6, rows);
    assertEquals(180, ConfigLayout.contentHeight(rows));
  }

  @Test
  void absentControlReducesCountByExactlyOne() {
    assertEquals(5, ConfigLayout.rowCount(true, true, true, false, true, true));
    assertEquals(0, ConfigLayout.rowCount(false, false));
    assertEquals(0, ConfigLayout.rowCount());
  }

  @Test
  void centersWhenContentFits() {
    // viewport = 240 - 24 = 216 >= 180
    assertEquals(216, ConfigLayout.viewport(240));
    assertTrue(ConfigLayout.fits(240, 180));
    assertEquals(30, ConfigLayout.startY(240, 180, 0));
    // scroll is ignored when centered
    assertEquals(30, ConfigLayout.startY(240, 180, 50));
  }

  @Test
  void exactFitCentersAndOnePixelOverScrolls() {
    // screen 204: viewport 180, exactly fits
    assertTrue(ConfigLayout.fits(204, 180));
    assertEquals(12, ConfigLayout.startY(204, 180, 7));
    // screen 203: viewport 179 < 180, scrolls
    assertFalse(ConfigLayout.fits(203, 180));
    assertEquals(12, ConfigLayout.startY(203, 180, 0));
    assertEquals(2, ConfigLayout.startY(203, 180, 10));
  }

  @Test
  void sixRowsFitWhereDoubleCountedSevenWouldNot() {
    // Regression: the double-counted death clip row made 7 rows (210 px) instead of 6 (180 px).
    assertTrue(ConfigLayout.fits(204, ConfigLayout.contentHeight(6)));
    assertFalse(ConfigLayout.fits(204, ConfigLayout.contentHeight(7)));
  }
}
