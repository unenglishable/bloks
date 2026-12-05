package dev.bloks.beautiful_day_counter.mixin.client;

import dev.bloks.beautiful_day_counter.DayCalc;
import dev.bloks.beautiful_day_counter.client.state.ClientState;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {
  @Shadow @Final @Mutable private Component deathScore;

  @Unique private Component beautiful_day_counter$baseScoreText;

  @Unique
  private static final SoundEvent BEAUTIFUL_DAY_COUNTER$HIKARI_CLIP =
      SoundEvent.createVariableRangeEvent(
          Identifier.fromNamespaceAndPath("beautiful_day_counter", "hikari_8_bit"));

  @Unique private boolean beautiful_day_counter$clipPlayed;

  protected DeathScreenMixin(Component title) {
    super(title);
  }

  @Inject(method = "extractRenderState", at = @At("HEAD"))
  private void beautiful_day_counter$decorateScoreText(
      GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    if (beautiful_day_counter$baseScoreText == null) {
      beautiful_day_counter$baseScoreText = deathScore;
    } else {
      deathScore = beautiful_day_counter$baseScoreText;
    }
    long day = ClientState.get().getCurrentDay();
    var mc = Minecraft.getInstance();
    if (day <= 0 && mc != null && mc.level != null) {
      day = DayCalc.dayFor(mc.level.getOverworldClockTime());
    }
    if (day <= 0 || mc == null) {
      return;
    }
    if (mc.level != null && mc.level.getLevelData().isHardcore()) {
      String label = ClientState.get().getDayLabel();
      Component decorated =
          beautiful_day_counter$baseScoreText
              .copy()
              .append(Component.literal(" • " + label + " " + Math.max(day, 1)));
      deathScore = decorated;
      beautiful_day_counter$maybePlayClip(mc);
    }
  }

  @Inject(method = "extractRenderState", at = @At("TAIL"))
  private void beautiful_day_counter$restoreScoreText(
      GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    if (beautiful_day_counter$baseScoreText != null) {
      deathScore = beautiful_day_counter$baseScoreText;
    }
  }

  @Inject(method = "init", at = @At("TAIL"))
  private void beautiful_day_counter$resetClip(CallbackInfo ci) {
    beautiful_day_counter$clipPlayed = false;
  }

  @Unique
  private void beautiful_day_counter$maybePlayClip(Minecraft mc) {
    if (beautiful_day_counter$clipPlayed || !ClientState.get().isDeathClipEnabled()) {
      return;
    }
    var player = mc.player;
    if (player == null) {
      return;
    }
    player.playSound(BEAUTIFUL_DAY_COUNTER$HIKARI_CLIP, 1.0F, 1.0F);
    beautiful_day_counter$clipPlayed = true;
  }

  @Unique
  private static String beautiful_day_counter$describeWorld(Minecraft mc) {
    var world = mc.level;
    if (world == null) {
      return "";
    }
    boolean hardcore = world.getLevelData().isHardcore();
    var gameMode = mc.gameMode != null ? mc.gameMode.getPlayerMode() : null;
    var difficulty = world.getDifficulty();

    StringBuilder builder = new StringBuilder();
    if (hardcore) {
      builder.append("Hardcore");
    } else if (gameMode != null) {
      builder.append(capitalize(gameMode.name().toLowerCase(Locale.ROOT)));
    }

    if (difficulty != null) {
      if (!builder.isEmpty()) {
        builder.append(" • ");
      }
      builder.append(capitalize(difficulty.getSerializedName()));
    }
    return builder.toString();
  }

  @Unique
  private static String capitalize(String input) {
    if (input == null || input.isEmpty()) {
      return "";
    }
    if (input.length() == 1) {
      return input.toUpperCase(Locale.ROOT);
    }
    return Character.toUpperCase(input.charAt(0)) + input.substring(1);
  }
}
