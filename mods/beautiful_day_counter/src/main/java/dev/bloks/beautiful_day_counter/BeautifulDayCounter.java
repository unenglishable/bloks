package dev.bloks.beautiful_day_counter;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entrypoint. Feature code is re-ported per Minecraft version; empty for now. */
public class BeautifulDayCounter implements ModInitializer {
  public static final String MOD_ID = "beautiful_day_counter";
  public static final String DISPLAY_NAME = "Beautiful Day Counter";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  @Override
  public void onInitialize() {
    LOGGER.info("Initializing {}", MOD_ID);
  }
}
