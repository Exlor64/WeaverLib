package dev.weaverlib.essentia;

import dev.weaverlib.WeaverLib;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Current movement controls for the held Aer glide. */
public record AerGlideInput(boolean forward, boolean backward, boolean left, boolean right, boolean ascend)
        implements CustomPacketPayload {
    public static final Type<AerGlideInput> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "aer_glide_input"));
    public static final StreamCodec<ByteBuf, AerGlideInput> CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, AerGlideInput::forward,
        ByteBufCodecs.BOOL, AerGlideInput::backward,
        ByteBufCodecs.BOOL, AerGlideInput::left,
        ByteBufCodecs.BOOL, AerGlideInput::right,
        ByteBufCodecs.BOOL, AerGlideInput::ascend,
        AerGlideInput::new);

    @Override
    public Type<AerGlideInput> type() { return TYPE; }
}
