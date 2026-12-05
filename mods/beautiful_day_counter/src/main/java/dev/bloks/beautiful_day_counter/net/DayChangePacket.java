package dev.bloks.beautiful_day_counter.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server-to-client day change packet: channel id and wire codec (a single VarLong). */
public final class DayChangePacket {
  /** Channel the server sends day changes on. */
  public static final ResourceLocation CHANNEL =
      new ResourceLocation("beautiful_day_counter", "day_change");

  private DayChangePacket() {}

  /** Writes the day to the buffer as a VarLong. */
  public static void write(FriendlyByteBuf buf, long day) {
    buf.writeVarLong(day);
  }

  /** Reads a day previously written by {@link #write}. */
  public static long read(FriendlyByteBuf buf) {
    return buf.readVarLong();
  }
}
