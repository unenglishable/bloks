package dev.bloks.beautiful_day_counter;

import dev.bloks.beautiful_day_counter.net.DayChangePacket;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entrypoint: detects overworld day changes and broadcasts them to all players. */
public class BeautifulDayCounter implements ModInitializer {
  public static final String MOD_ID = "beautiful_day_counter";
  public static final String DISPLAY_NAME = "Beautiful Day Counter";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  private final DayTracker tracker = new DayTracker();

  @Override
  public void onInitialize() {
    LOGGER.info("Initializing {}", MOD_ID);

    ServerTickEvents.END_SERVER_TICK.register(this::onEndServerTick);
  }

  private void onEndServerTick(MinecraftServer server) {
    // Use overworld time as the canonical day counter
    ServerLevel world = server.overworld();
    long day = DayCalc.dayFor(world.getDayTime());
    if (tracker.update(day)) {
      LOGGER.info("Welcome to Day {}!", day);
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        DayChangePacket.write(buf, day);
        ServerPlayNetworking.send(player, DayChangePacket.CHANNEL, buf);
      }
    }
  }
}
