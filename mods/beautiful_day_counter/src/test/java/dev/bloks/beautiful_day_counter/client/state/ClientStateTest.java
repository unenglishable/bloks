package dev.bloks.beautiful_day_counter.client.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClientStateTest {
  private final ClientState s = ClientState.get();

  @BeforeEach
  void reset() {
    if (!s.isHudVisible()) {
      s.toggleHudVisible();
    }
    s.setCurrentDay(0L);
    s.setDayLabel("Day");
    s.setHudCorner("bottom_right");
    s.setToastEnabled(true);
    s.setToastActive(false);
    s.setDeathClipEnabled(true);
    s.resetOverlayTick();
  }

  @Test
  void isSingleton() {
    assertSame(s, ClientState.get());
  }

  @Test
  void defaults() {
    assertTrue(s.isHudVisible());
    assertEquals(0L, s.getCurrentDay());
    assertEquals("Day", s.getDayLabel());
    assertEquals("bottom_right", s.getHudCorner());
    assertTrue(s.isToastEnabled());
    assertFalse(s.isToastActive());
    assertTrue(s.isDeathClipEnabled());
    assertEquals(0, s.getTickSinceOverlayUpdate());
  }

  @Test
  void toggleFlipsHudVisibility() {
    s.toggleHudVisible();
    assertFalse(s.isHudVisible());
    s.toggleHudVisible();
    assertTrue(s.isHudVisible());
  }

  @Test
  void settersRoundTrip() {
    s.setCurrentDay(42L);
    s.setDayLabel("Sol");
    s.setHudCorner("top_left");
    s.setToastEnabled(false);
    s.setToastActive(true);
    s.setDeathClipEnabled(false);
    assertEquals(42L, s.getCurrentDay());
    assertEquals("Sol", s.getDayLabel());
    assertEquals("top_left", s.getHudCorner());
    assertFalse(s.isToastEnabled());
    assertTrue(s.isToastActive());
    assertFalse(s.isDeathClipEnabled());
  }

  @Test
  void overlayTickIncrementsAndResets() {
    s.incrementOverlayTick();
    s.incrementOverlayTick();
    assertEquals(2, s.getTickSinceOverlayUpdate());
    s.resetOverlayTick();
    assertEquals(0, s.getTickSinceOverlayUpdate());
  }
}
