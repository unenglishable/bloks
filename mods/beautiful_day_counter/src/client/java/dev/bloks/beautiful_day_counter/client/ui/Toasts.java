package dev.bloks.beautiful_day_counter.client.ui;

import dev.bloks.beautiful_day_counter.client.state.ClientState;
import dev.bloks.beautiful_day_counter.ui.ToastTiming;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Entry point for showing the day toast on the 1.20.1 {@code ToastComponent}. */
public final class Toasts {
  private Toasts() {}

  public static void showDayToast(long day, String label) {
    Minecraft mc = Minecraft.getInstance();
    if (mc == null) {
      return;
    }
    ClientState state = ClientState.get();
    // Prevent queuing multiple toasts at once
    if (!ToastTiming.mayShow(state.isToastActive())) {
      return;
    }
    state.setToastActive(true);
    Component title = Component.literal(ToastTiming.title(label, day));
    mc.getToasts()
        .addToast(new DayToast(title, ToastTiming.DISPLAY_MS, () -> state.setToastActive(false)));
  }
}
