package dev.bloks.beautiful_day_counter.client.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Minimal custom toast using Mojang-named 26.x APIs. Draws a single line of text for a fixed
 * duration.
 */
public final class DayToast implements Toast {
  private final Component title;
  private final long displayMs;
  private final Runnable onHide;
  private long startTime = -1L;
  private boolean notified = false;
  private Visibility visibility = Visibility.SHOW;

  public DayToast(Component title, long displayMs, Runnable onHide) {
    this.title = title;
    this.displayMs = displayMs;
    this.onHide = onHide;
  }

  @Override
  public void extractRenderState(GuiGraphicsExtractor context, Font font, long time) {
    // Layout constants
    int pad = 8;
    int iconSize = 16;
    int iconPad = 6;

    int textW = font.width(title);
    // Space: [pad][clock 16][pad][text][pad]
    int bw = Math.max(140, pad + iconSize + iconPad + textW + pad);
    int bh = Math.max(24, font.lineHeight + pad);
    int bx = 0;
    int by = 0;

    // Background with soft golden color and 75% opacity (alpha ~ 0xBF/0xC0)
    context.fill(bx, by, bx + bw, by + bh, 0xBFFFCC66);
    // Subtle border
    int border = 0x80E6B450;
    context.fill(bx, by, bx + bw, by + 1, border);
    context.fill(bx, by + bh - 1, bx + bw, by + bh, border);
    context.fill(bx, by, bx + 1, by + bh, border);
    context.fill(bx + bw - 1, by, bx + bw, by + bh, border);

    int iconX = bx + pad;
    int iconY = by + (bh - iconSize) / 2;
    // Left icon: clock item
    context.item(new ItemStack(Items.CLOCK), iconX, iconY);

    // Bright, readable text with shadow, vertically centered
    int textX = iconX + iconSize + iconPad;
    int textY = by + (bh - font.lineHeight) / 2;
    context.text(font, title, textX, textY, 0xFFFFFFFF, true);

    // No right icon (moon) after de-scope of moon feature
  }

  @Override
  public void update(ToastManager manager, long time) {
    if (startTime < 0) {
      startTime = time;
    }
    if (time - startTime >= displayMs) {
      visibility = Visibility.HIDE;
      if (!notified && onHide != null) {
        notified = true;
        onHide.run();
      }
    }
  }

  @Override
  public Visibility getWantedVisibility() {
    return visibility;
  }
}
