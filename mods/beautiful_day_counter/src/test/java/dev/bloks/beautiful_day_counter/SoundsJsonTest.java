package dev.bloks.beautiful_day_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class SoundsJsonTest {
  private static final String NS = "beautiful_day_counter";

  @Test
  void everyReferencedSoundResolvesToAnOggAsset() throws IOException {
    JsonObject root;
    try (InputStream in = getClass().getResourceAsStream("/assets/" + NS + "/sounds.json")) {
      assertNotNull(in, "sounds.json missing from classpath");
      try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
        root = JsonParser.parseReader(reader).getAsJsonObject();
      }
    }
    assertTrue(root.has("hikari_8_bit"), "death jingle event must be registered");
    int checked = 0;
    for (String event : root.keySet()) {
      for (JsonElement entry : root.getAsJsonObject(event).getAsJsonArray("sounds")) {
        String name =
            entry.isJsonObject()
                ? entry.getAsJsonObject().get("name").getAsString()
                : entry.getAsString();
        assertTrue(name.startsWith(NS + ":"), name);
        String path = "/assets/" + NS + "/sounds/" + name.substring(NS.length() + 1) + ".ogg";
        try (InputStream ogg = getClass().getResourceAsStream(path)) {
          assertNotNull(ogg, "missing asset " + path);
          assertEquals("OggS", new String(ogg.readNBytes(4), StandardCharsets.US_ASCII));
        }
        checked++;
      }
    }
    assertNotEquals(0, checked);
  }
}
