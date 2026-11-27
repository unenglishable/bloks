package dev.bloks.beautiful_day_counter.net;

import dev.bloks.beautiful_day_counter.BeautifulDayCounter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record DayChangePayload(long day) implements CustomPacketPayload {
  public static final Type<DayChangePayload> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath(BeautifulDayCounter.MOD_ID, "day_change"));
  public static final StreamCodec<FriendlyByteBuf, DayChangePayload> CODEC =
      StreamCodec.of(DayChangePayload::write, DayChangePayload::read);

  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }

  public static DayChangePayload read(FriendlyByteBuf buf) {
    return new DayChangePayload(buf.readVarLong());
  }

  public static void write(FriendlyByteBuf buf, DayChangePayload payload) {
    buf.writeVarLong(payload.day);
  }
}
