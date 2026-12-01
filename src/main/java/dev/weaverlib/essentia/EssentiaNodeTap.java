package dev.weaverlib.essentia;

import dev.weaverlib.WeaverLib;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record EssentiaNodeTap(BlockPos pos) implements CustomPacketPayload {
    public static final Type<EssentiaNodeTap> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "essentia_node_tap"));
    public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, EssentiaNodeTap> CODEC =
        StreamCodec.composite(BlockPos.STREAM_CODEC, EssentiaNodeTap::pos, EssentiaNodeTap::new);

    @Override
    public Type<EssentiaNodeTap> type() {
        return TYPE;
    }
}
