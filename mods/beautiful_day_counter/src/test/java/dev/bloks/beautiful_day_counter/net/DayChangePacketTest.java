package dev.bloks.beautiful_day_counter.net;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

class DayChangePacketTest {
  private static byte[] bytes(FriendlyByteBuf buf) {
    return ByteBufUtil.getBytes(buf);
  }

  @Test
  void channelId() {
    assertEquals("beautiful_day_counter:day_change", DayChangePacket.CHANNEL.toString());
  }

  @Test
  void roundTripsAndMatchesVarLongWireFormat() {
    long[] days = {0L, 1L, 24000L, Long.MAX_VALUE};
    for (long day : days) {
      FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
      DayChangePacket.write(buf, day);
      FriendlyByteBuf expected = new FriendlyByteBuf(Unpooled.buffer());
      assertSame(expected, expected.writeVarLong(day));
      assertArrayEquals(bytes(expected), bytes(buf), "wire bytes for " + day);
      assertEquals(day, DayChangePacket.read(buf));
      assertEquals(0, buf.readableBytes());
    }
  }
}
