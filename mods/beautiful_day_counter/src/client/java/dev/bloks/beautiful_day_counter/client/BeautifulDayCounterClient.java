package dev.bloks.beautiful_day_counter.client;

import dev.bloks.beautiful_day_counter.BeautifulDayCounter;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client entrypoint. Feature code is re-ported per Minecraft version; empty for now. */
public class BeautifulDayCounterClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger(BeautifulDayCounter.MOD_ID);

  @Override
  public void onInitializeClient() {
    LOGGER.info("Initializing {} (client)", BeautifulDayCounter.MOD_ID);
  }
}
