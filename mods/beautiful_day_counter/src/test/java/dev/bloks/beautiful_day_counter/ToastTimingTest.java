package dev.bloks.beautiful_day_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.bloks.beautiful_day_counter.ui.ToastTiming;
import org.junit.jupiter.api.Test;

class ToastTimingTest {
  @Test
  void displayDurationIsFiveSeconds() {
    assertEquals(5000L, ToastTiming.DISPLAY_MS);
  }

  @Test
  void titleIsLabelSpaceDay() {
    assertEquals("Day 1", ToastTiming.title("Day", 1));
    assertEquals("Day 123456789012", ToastTiming.title("Day", 123456789012L));
  }

  @Test
  void emptyLabelKeepsLeadingSpace() {
    assertEquals(" 7", ToastTiming.title("", 7));
  }

  @Test
  void notExpiredBeforeDuration() {
    assertFalse(ToastTiming.isExpired(0, 5000));
    assertFalse(ToastTiming.isExpired(4999, 5000));
  }

  @Test
  void expiredAtAndAfterDuration() {
    assertTrue(ToastTiming.isExpired(5000, 5000));
    assertTrue(ToastTiming.isExpired(5001, 5000));
  }

  @Test
  void guardAllowsOnlyWhenIdle() {
    assertTrue(ToastTiming.mayShow(false));
    assertFalse(ToastTiming.mayShow(true));
  }
}
