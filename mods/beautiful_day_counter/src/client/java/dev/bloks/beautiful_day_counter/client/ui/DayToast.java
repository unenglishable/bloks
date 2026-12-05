package dev.bloks.beautiful_day_counter.client.ui;

import dev.bloks.beautiful_day_counter.ui.ToastTiming;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Custom toast: clock icon plus one line of text on a golden panel for a fixed duration. */
public final class DayToast implements Toast {
  private static final int PAD = 8;
  private static final int ICON_SIZE = 16;
  private static final int ICON_PAD = 6;

  private final Component title;
  private final long displayMs;
  private final Runnable onHide;
  private final int boxWidth;
  private final int boxHeight;
  private boolean notified = false;

  public DayToast(Component title, long displayMs, Runnable onHide) {
    this.title = title;
    this.displayMs = displayMs;
    this.onHide = onHide;
    Font font = Minecraft.getInstance().font;
    // Space: [pad][clock 16][pad][text][pad]
    this.boxWidth = Math.max(140, PAD + ICON_SIZE + ICON_PAD + font.width(title) + PAD);
    this.boxHeight = Math.max(24, font.lineHeight + PAD);
  }

  @Override
  public int width() {
    return boxWidth;
  }

  @Override
  public int height() {
    return boxHeight;
  }

  @Override
  public Visibility render(GuiGraphics graphics, ToastComponent toasts, long timeSinceVisible) {
    if (ToastTiming.isExpired(timeSinceVisible, displayMs)) {
      finish();
      return Visibility.HIDE;
    }
    if (toasts.getMinecraft().level == null) {
      // World closed: release the one-at-a-time guard instead of waiting for the timeout.
      finish();
      return Visibility.HIDE;
    }
    Font font = toasts.getMinecraft().font;
    int bw = boxWidth;
    int bh = boxHeight;

    // Soft golden background at ~75% opacity
    graphics.fill(0, 0, bw, bh, 0xBFFFCC66);
    // Subtle border
    int border = 0x80E6B450;
    graphics.fill(0, 0, bw, 1, border);
    graphics.fill(0, bh - 1, bw, bh, border);
    graphics.fill(0, 0, 1, bh, border);
    graphics.fill(bw - 1, 0, bw, bh, border);

    graphics.renderItem(new ItemStack(Items.CLOCK), PAD, (bh - ICON_SIZE) / 2);
    graphics.drawString(
        font, title, PAD + ICON_SIZE + ICON_PAD, (bh - font.lineHeight) / 2, 0xFFFFFFFF, true);
    return Visibility.SHOW;
  }

  private void finish() {
    if (!notified && onHide != null) {
      notified = true;
      onHide.run();
    }
  }
}
