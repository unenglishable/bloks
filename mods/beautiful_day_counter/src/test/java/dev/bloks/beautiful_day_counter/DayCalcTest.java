package dev.bloks.beautiful_day_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Unit tests for {@link DayCalc}: day = (timeOfDay / 24000) + 1. */
public class DayCalcTest {
  @Test
  void ticksPerDayConstant() {
    assertEquals(24000L, DayCalc.TICKS_PER_DAY);
  }

  @Test
  void dayStartsAtOne() {
    assertEquals(1L, DayCalc.dayFor(0));
    assertEquals(1L, DayCalc.dayFor(23999));
  }

  @Test
  void dayIncrementsAt24000() {
    assertEquals(2L, DayCalc.dayFor(24000));
    assertEquals(2L, DayCalc.dayFor(24001));
    assertEquals(3L, DayCalc.dayFor(48000));
  }

  @Test
  void exactBoundaries() {
    assertEquals(1L, DayCalc.dayFor(0));
    assertEquals(1L, DayCalc.dayFor(23999));
    assertEquals(2L, DayCalc.dayFor(24000));
    assertEquals(2L, DayCalc.dayFor(47999));
    assertEquals(3L, DayCalc.dayFor(48000));
  }

  @Test
  void largeTimes() {
    assertEquals(1001L, DayCalc.dayFor(1000L * 24000L));
    assertEquals(5001L, DayCalc.dayFor(5000L * 24000L));
  }
}
