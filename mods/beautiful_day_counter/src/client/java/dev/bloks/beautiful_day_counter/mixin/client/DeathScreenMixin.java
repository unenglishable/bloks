package dev.bloks.beautiful_day_counter.mixin.client;

import dev.bloks.beautiful_day_counter.DeathDecoration;
import dev.bloks.beautiful_day_counter.client.state.ClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {
  @Shadow private Component deathScore;

  @Unique private Component beautiful_day_counter$baseScoreText;

  @Unique
  private static final SoundEvent BEAUTIFUL_DAY_COUNTER$HIKARI_CLIP =
      SoundEvent.createVariableRangeEvent(
          new ResourceLocation("beautiful_day_counter", "hikari_8_bit"));

  @Unique private boolean beautiful_day_counter$clipPlayed;

  protected DeathScreenMixin(Component title) {
    super(title);
  }

  @Inject(method = "render", at = @At("HEAD"))
  private void beautiful_day_counter$decorateScoreText(
      GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
    if (beautiful_day_counter$baseScoreText == null) {
      beautiful_day_counter$baseScoreText = deathScore;
    } else {
      deathScore = beautiful_day_counter$baseScoreText;
    }
    var mc = Minecraft.getInstance();
    var level = mc.level;
    long day =
        DeathDecoration.resolveDay(
            ClientState.get().getCurrentDay(),
            level != null,
            level != null ? level.getDayTime() : 0L);
    if (level == null
        || beautiful_day_counter$baseScoreText == null
        || !DeathDecoration.shouldDecorate(day, level.getLevelData().isHardcore())) {
      return;
    }
    String suffix = DeathDecoration.suffix(ClientState.get().getDayLabel(), day);
    deathScore = beautiful_day_counter$baseScoreText.copy().append(Component.literal(suffix));
    beautiful_day_counter$maybePlayClip(mc);
  }

  @Inject(method = "render", at = @At("TAIL"))
  private void beautiful_day_counter$restoreScoreText(
      GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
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
    if (!DeathDecoration.shouldPlayClip(
        beautiful_day_counter$clipPlayed, ClientState.get().isDeathClipEnabled())) {
      return;
    }
    var player = mc.player;
    if (player == null) {
      return;
    }
    player.playSound(BEAUTIFUL_DAY_COUNTER$HIKARI_CLIP, 1.0F, 1.0F);
    beautiful_day_counter$clipPlayed = true;
  }
}
