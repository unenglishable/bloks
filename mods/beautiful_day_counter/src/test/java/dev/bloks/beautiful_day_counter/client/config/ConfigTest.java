package dev.bloks.beautiful_day_counter.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigTest {
  @TempDir Path dir;

  @Test
  void defaultsAreExpected() {
    Config c = new Config();
    assertEquals("Day", c.label);
    assertTrue(c.hudVisible);
    assertTrue(c.showToast);
    assertEquals("bottom_right", c.hudCorner);
    assertTrue(c.playDeathClip);
  }

  @Test
  void missingFileYieldsDefaults() {
    Config c = Config.load(dir.resolve("absent.json"));
    assertEquals("Day", c.label);
    assertTrue(c.hudVisible);
    assertTrue(c.showToast);
    assertEquals("bottom_right", c.hudCorner);
    assertTrue(c.playDeathClip);
  }

  @Test
  void roundTripPreservesEveryField() {
    Path p = dir.resolve("nested/cfg.json");
    Config c = new Config();
    c.label = "Sol";
    c.hudVisible = false;
    c.showToast = false;
    c.hudCorner = "top_left";
    c.playDeathClip = false;
    c.save(p);

    Config r = Config.load(p);
    assertEquals("Sol", r.label);
    assertFalse(r.hudVisible);
    assertFalse(r.showToast);
    assertEquals("top_left", r.hudCorner);
    assertFalse(r.playDeathClip);
  }

  @Test
  void writesStableJsonKeys() throws IOException {
    Path p = dir.resolve("cfg.json");
    new Config().save(p);
    String json = Files.readString(p);
    for (String key :
        new String[] {"label", "hudVisible", "showToast", "hudCorner", "playDeathClip"}) {
      assertTrue(json.contains("\"" + key + "\""), key);
    }
  }

  @Test
  void partialFileKeepsDefaultsForMissingFields() throws IOException {
    Path p = dir.resolve("cfg.json");
    Files.writeString(p, "{\"label\":\"Sol\"}");
    Config c = Config.load(p);
    assertEquals("Sol", c.label);
    assertTrue(c.hudVisible);
    assertTrue(c.showToast);
    assertEquals("bottom_right", c.hudCorner);
    assertTrue(c.playDeathClip);
  }
}
