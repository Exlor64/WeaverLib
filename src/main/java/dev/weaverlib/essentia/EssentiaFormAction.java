package dev.weaverlib.essentia;

import dev.weaverlib.WeaverLib;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EssentiaFormAction(int action) implements CustomPacketPayload {
    public static final int TOGGLE = 0;
    public static final int POWER = 1;
    public static final int AER_BLOCK_BURST = 2;
    public static final int AER_AIR_PUSH = 3;
    public static final int AER_WIND_BLADE = 4;
    public static final int AER_REPULSE = 5;
    public static final int AER_JUMP = 6;
    public static final Type<EssentiaFormAction> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "essentia_form_action"));
    public static final StreamCodec<ByteBuf, EssentiaFormAction> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, EssentiaFormAction::action, EssentiaFormAction::new);

    @Override
    public Type<EssentiaFormAction> type() {
        return TYPE;
    }
}
