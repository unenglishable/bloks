package dev.bloks.beautiful_day_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DeathDecorationTest {
  @Test
  void resolveDayPrefersClientDay() {
    assertEquals(7L, DeathDecoration.resolveDay(7L, true, 999999L));
  }

  @Test
  void resolveDayFallsBackToWorldClock() {
    assertEquals(1L, DeathDecoration.resolveDay(0L, true, 23999L));
    assertEquals(3L, DeathDecoration.resolveDay(0L, true, 48000L));
  }

  @Test
  void resolveDayWithoutWorldKeepsClientDay() {
    assertEquals(0L, DeathDecoration.resolveDay(0L, false, 48000L));
  }

  @Test
  void decoratesOnlyHardcoreWithPositiveDay() {
    assertTrue(DeathDecoration.shouldDecorate(1L, true));
    assertFalse(DeathDecoration.shouldDecorate(1L, false));
    assertFalse(DeathDecoration.shouldDecorate(0L, true));
    assertFalse(DeathDecoration.shouldDecorate(-4L, true));
  }

  @Test
  void suffixFormatsLabelAndDay() {
    assertEquals(" • Day 12", DeathDecoration.suffix("Day", 12L));
    assertEquals(" • Dia 1", DeathDecoration.suffix("Dia", 0L));
  }

  @Test
  void clipPlaysOnceAndOnlyWhenEnabled() {
    assertTrue(DeathDecoration.shouldPlayClip(false, true));
    assertFalse(DeathDecoration.shouldPlayClip(true, true));
    assertFalse(DeathDecoration.shouldPlayClip(false, false));
    assertFalse(DeathDecoration.shouldPlayClip(true, false));
  }
}
