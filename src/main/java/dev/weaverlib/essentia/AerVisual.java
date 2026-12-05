package dev.weaverlib.essentia;

import dev.weaverlib.WeaverLib;
import io.netty.buffer.ByteBuf;
import java.util.function.Consumer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** Small server-to-client visual cues for the Aer powers. All shapes are rendered as smooth geometry. */
public record AerVisual(int effect, boolean active, int entityId, Vec3 origin, Vec3 direction, Vec3 axis,
                        float scale, int duration) implements CustomPacketPayload {
    public static final int SLASH = 0, GUST = 1, VACUUM = 2, SHIELD = 3, GLIDE = 4, FLIGHT = 5,
        BURST = 6, BLADE = 7;
    public static final Type<AerVisual> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID, "aer_visual"));
    public static final StreamCodec<ByteBuf, AerVisual> CODEC = StreamCodec.of((buf, visual) -> {
        buf.writeByte(visual.effect).writeBoolean(visual.active).writeInt(visual.entityId);
        writeVec(buf, visual.origin); writeVec(buf, visual.direction); writeVec(buf, visual.axis);
        buf.writeFloat(visual.scale).writeInt(visual.duration);
    }, buf -> new AerVisual(buf.readUnsignedByte(), buf.readBoolean(), buf.readInt(),
        readVec(buf), readVec(buf), readVec(buf), buf.readFloat(), buf.readInt()));
    private static Consumer<AerVisual> receiver = visual -> {};

    private static void writeVec(ByteBuf buf, Vec3 value) {
        buf.writeDouble(value.x).writeDouble(value.y).writeDouble(value.z);
    }
    private static Vec3 readVec(ByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }
    public static void receiver(Consumer<AerVisual> callback) { receiver = callback; }
    public void receive() { receiver.accept(this); }
    @Override public Type<AerVisual> type() { return TYPE; }

    public static void send(ServerPlayer player, int effect, boolean active, Vec3 origin,
            Vec3 direction, Vec3 axis, double scale, int duration) {
        var cue = new AerVisual(effect, active, player.getId(), origin, direction, axis,
            (float) scale, duration);
        PacketDistributor.sendToPlayersNear(player.serverLevel(), null, origin.x, origin.y, origin.z,
            Math.max(96, Math.min(256, scale + 32)), cue);
    }
}
