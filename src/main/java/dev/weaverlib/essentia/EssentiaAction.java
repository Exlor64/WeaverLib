package dev.weaverlib.essentia;

import dev.weaverlib.WeaverLib;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EssentiaAction(int action) implements CustomPacketPayload {
    public static final int TOGGLE = 0;
    public static final int POWER = 1;
    public static final int AER_BLOCK_BURST = 2;
    public static final int AER_AIR_PUSH = 3;
    public static final int AER_WIND_BLADE = 4;
    public static final int AER_VACUUM = 5;
    public static final int AER_JUMP = 6;
    public static final int AER_WIND_CHARGE_START = 7;
    public static final int AER_WIND_CHARGE_RELEASE = 8;
    public static final int AER_GUST = 9;
    public static final int AER_GLIDE_START = 10;
    public static final int AER_GLIDE_STOP = 11;
    public static final int AER_SHIELD_START = 12;
    public static final int AER_SHIELD_STOP = 13;
    public static final int AER_FLIGHT_TOGGLE = 14;
    public static final Type<EssentiaAction> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "essentia_action"));
    public static final StreamCodec<ByteBuf, EssentiaAction> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, EssentiaAction::action, EssentiaAction::new);

    @Override
    public Type<EssentiaAction> type() {
        return TYPE;
    }
}
