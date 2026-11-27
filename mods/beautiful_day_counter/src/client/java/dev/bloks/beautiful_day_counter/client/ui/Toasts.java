package dev.bloks.beautiful_day_counter.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Toasts {
  private Toasts() {}

  public static void showDayToast(long day, String label) {
    Minecraft mc = Minecraft.getInstance();
    if (mc == null) {
      return;
    }
    Component title = Component.literal(label + " " + day);
    // Prevent queuing multiple toasts at once
    var state = dev.bloks.beautiful_day_counter.client.state.ClientState.get();
    if (state.isToastActive()) {
      return;
    }
    state.setToastActive(true);
    mc.gui.toastManager().addToast(new DayToast(title, 5000, () -> state.setToastActive(false)));
  }
}
