package dev.bloks.beautiful_day_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DayTrackerTest {
  @Test
  void firstTickRecordsWithoutBroadcast() {
    DayTracker t = new DayTracker();
    assertEquals(-1L, t.lastDay());
    assertFalse(t.update(5L));
    assertEquals(5L, t.lastDay());
  }

  @Test
  void sameDayDoesNotBroadcast() {
    DayTracker t = new DayTracker();
    t.update(3L);
    assertFalse(t.update(3L));
    assertEquals(3L, t.lastDay());
  }

  @Test
  void incrementBroadcastsOnce() {
    DayTracker t = new DayTracker();
    t.update(1L);
    assertTrue(t.update(2L));
    assertFalse(t.update(2L));
    assertEquals(2L, t.lastDay());
  }

  @Test
  void jumpBroadcastsAndTracksNewDay() {
    DayTracker t = new DayTracker();
    t.update(2L);
    assertTrue(t.update(500L));
    assertEquals(500L, t.lastDay());
  }

  @Test
  void decreaseBroadcastsLikeMain() {
    DayTracker t = new DayTracker();
    t.update(10L);
    assertTrue(t.update(1L));
    assertEquals(1L, t.lastDay());
    assertFalse(t.update(1L));
  }

  @Test
  void dayBoundaryViaDayCalc() {
    DayTracker t = new DayTracker();
    assertFalse(t.update(DayCalc.dayFor(0L)));
    assertFalse(t.update(DayCalc.dayFor(23999L)));
    assertTrue(t.update(DayCalc.dayFor(24000L)));
    assertEquals(2L, t.lastDay());
  }
}
