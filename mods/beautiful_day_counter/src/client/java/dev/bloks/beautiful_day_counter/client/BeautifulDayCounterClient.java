package dev.bloks.beautiful_day_counter.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.bloks.beautiful_day_counter.DayCalc;
import dev.bloks.beautiful_day_counter.client.config.Config;
import dev.bloks.beautiful_day_counter.client.state.ClientState;
import dev.bloks.beautiful_day_counter.client.ui.Toasts;
import dev.bloks.beautiful_day_counter.net.DayChangePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BeautifulDayCounterClient implements ClientModInitializer {
  public static final Logger LOGGER = LoggerFactory.getLogger("beautiful_day_counter:client");
  private KeyMapping toggleKey;

  @Override
  public void onInitializeClient() {
    LOGGER.info("Client init: Beautiful Day Counter");
    // Load config and apply to live state
    Config cfg = Config.load();
    ClientState.get().setDayLabel(cfg.label);
    ClientState.get().setHudCorner(cfg.hudCorner);
    ClientState.get().setToastEnabled(cfg.showToast);
    ClientState.get().setDeathClipEnabled(cfg.playDeathClip);
    if (ClientState.get().isHudVisible() != cfg.hudVisible) {
      ClientState.get().toggleHudVisible();
    }
    // Keybinding: toggle HUD on/off (default: H)
    var keyCategory =
        KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(
                dev.bloks.beautiful_day_counter.BeautifulDayCounter.MOD_ID, "controls"));
    toggleKey =
        KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                "key.beautiful_day_counter.toggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                keyCategory));
    // Register typed payload for S2C
    PayloadTypeRegistry.clientboundPlay().register(DayChangePayload.TYPE, DayChangePayload.CODEC);
    ClientPlayNetworking.registerGlobalReceiver(
        DayChangePayload.TYPE,
        (payload, context) -> {
          long day = payload.day();
          var client = Minecraft.getInstance();
          client.execute(() -> {
            ClientState.get().setCurrentDay(day);
            LOGGER.debug("Day updated from payload: {}", day);
            // Show native toast via ToastManager if enabled
            if (ClientState.get().isToastEnabled()) {
              Toasts.showDayToast(day, ClientState.get().getDayLabel());
            }
          });
        });

    // HUD overlay: render a subtle day counter each frame when visible
    HudElementRegistry.addLast(
        Identifier.fromNamespaceAndPath(
            dev.bloks.beautiful_day_counter.BeautifulDayCounter.MOD_ID, "day_counter"),
        (graphics, deltaTracker) -> {
          var mc = Minecraft.getInstance();
          var state = ClientState.get();
          if (mc == null || mc.player == null) {
            return;
          }
          if (!mc.player.isAlive()) {
            return;
          }
          if (mc.gui.hud.isHidden()) {
            return; // respect F1 Hide GUI
          }
          if (!state.isHudVisible()) {
            return;
          }
          long day = state.getCurrentDay();
          if (day <= 0 && mc.level != null) {
            // Fallback compute for first-frame visibility
            day = DayCalc.dayFor(mc.level.getOverworldClockTime());
          }
          String text = state.getDayLabel() + " " + Math.max(day, 1);
          int screenW = mc.getWindow().getGuiScaledWidth();
          int screenH = mc.getWindow().getGuiScaledHeight();
          int textW = mc.font.width(text);
          int textH = mc.font.lineHeight;
          int margin = 4;
          int x;
          int y;
          String corner = state.getHudCorner().toLowerCase();
          switch (corner) {
            case "top_left" -> {
              x = margin;
              y = margin;
            }
            case "top_right" -> {
              x = screenW - margin - textW;
              y = margin;
            }
            case "bottom_left" -> {
              x = margin;
              y = screenH - margin - textH;
            }
            default -> {
              x = screenW - margin - textW;
              y = screenH - margin - textH;
            }
          }
          // Draw day text (opaque white)
          graphics.text(mc.font, Component.literal(text), x, y, 0xFFFFFFFF, true);
        });

    // Client-only fallback: detect day change based on client world time if no packet arrives
    ClientTickEvents.END_CLIENT_TICK.register(client -> {
      if (client.level == null) {
        return;
      }
      long computedDay = DayCalc.dayFor(client.level.getOverworldClockTime());
      var state = ClientState.get();
      // Handle toggle key
      if (toggleKey != null && toggleKey.consumeClick()) {
        state.toggleHudVisible();
        cfg.hudVisible = state.isHudVisible();
        cfg.save();
        // Brief confirmation toast
        if (ClientState.get().isToastEnabled()) {
          Toasts.showDayToast(
              state.getCurrentDay(), state.isHudVisible() ? state.getDayLabel() : "");
        }
      }
      if (state.getCurrentDay() == 0L) {
        state.setCurrentDay(computedDay); // initialize on join to avoid catch-up toast
        return;
      }
      if (computedDay > state.getCurrentDay()) {
        state.setCurrentDay(computedDay);
        LOGGER.debug("Day advanced (client fallback): {}", computedDay);
        if (ClientState.get().isToastEnabled()) {
          Toasts.showDayToast(computedDay, state.getDayLabel());
        }
      }
      // No action-bar spam; HUD overlay renders each frame via HudRenderCallback
    });
  }
}
