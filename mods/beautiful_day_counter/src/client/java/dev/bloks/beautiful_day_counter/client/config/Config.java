package dev.bloks.beautiful_day_counter.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final String FILE_NAME = "beautiful_day_counter.json";

  @SerializedName("label")
  public String label = "Day";

  @SerializedName("hudVisible")
  public boolean hudVisible = true;

  @SerializedName("showToast")
  public boolean showToast = true;

  @SerializedName("hudCorner")
  public String hudCorner = "bottom_right"; // top_left, top_right, bottom_left, bottom_right

  @SerializedName("playDeathClip")
  public boolean playDeathClip = true;

  // Moon feature removed

  public static Path configPath() {
    return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
  }

  public static Config load() {
    return load(configPath());
  }

  /** Loads the config from an explicit path (test seam); defaults when the file is absent. */
  public static Config load(Path path) {
    if (Files.isRegularFile(path)) {
      try (Reader r = Files.newBufferedReader(path)) {
        return GSON.fromJson(r, Config.class);
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
    return new Config();
  }

  public void save() {
    save(configPath());
  }

  /** Saves the config to an explicit path (test seam). */
  public void save(Path path) {
    if (path == null) {
      return; // Defensive: SpotBugs null-safety for config path
    }
    try {
      Path dir = path.getParent();
      if (dir != null) {
        Files.createDirectories(dir);
      }
      try (Writer w = Files.newBufferedWriter(path)) {
        GSON.toJson(this, w);
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
