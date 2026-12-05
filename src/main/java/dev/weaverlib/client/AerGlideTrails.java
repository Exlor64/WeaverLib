package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Soft, short-lived wind sheets captured along each gliding player's movement path. */
final class AerGlideTrails {
    private static final double LIFETIME = 12.0;
    private record Key(int entityId, int lane) {}
    private record Sample(double time, Vec3 position) {}
    private static final Map<Key, ArrayDeque<Sample>> TRAILS = new HashMap<>();
    private static ClientLevel world;

    private AerGlideTrails() {}

    private static void setWorld(ClientLevel level) {
        if (world != level) { TRAILS.clear(); world = level; }
    }

    static void sample(Entity entity, float partial, double time) {
        ClientLevel level = Minecraft.getInstance().level;
        setWorld(level);
        if (level == null) return;
        Vec3 motion = entity.getDeltaMovement().multiply(1, 0, 1);
        if (motion.lengthSqr() < .006) return;
        Vec3 forward = motion.normalize();
        Vec3 side = new Vec3(forward.z, 0, -forward.x);
        Vec3 origin = entity.getPosition(partial).add(0, .12, 0);
        for (int lane = -1; lane <= 1; lane++) {
            var history = TRAILS.computeIfAbsent(new Key(entity.getId(), lane), key -> new ArrayDeque<>());
            Vec3 at = origin.add(side.scale(lane * .24));
            Sample last = history.peekLast();
            if (last == null || time - last.time() > .015) history.addLast(new Sample(time, at));
            while (!history.isEmpty() && (time - history.peekFirst().time() > LIFETIME
                    || history.size() > 96)) history.removeFirst();
        }
    }

    static void render(VertexConsumer out, PoseStack.Pose pose, Vec3 camera,
            double time, Set<Integer> activeGliders) {
        setWorld(Minecraft.getInstance().level);
        TRAILS.entrySet().removeIf(entry -> !activeGliders.contains(entry.getKey().entityId())
            || entry.getValue().isEmpty() || time - entry.getValue().peekLast().time() > LIFETIME);
        for (var entry : TRAILS.entrySet()) {
            int lane = entry.getKey().lane();
            Sample previous = null;
            for (Sample current : entry.getValue()) {
                if (previous != null) {
                    Vec3 segment = current.position().subtract(previous.position());
                    Vec3 across = segment.multiply(1, 0, 1);
                    if (across.lengthSqr() > 1.0E-5) {
                        across = new Vec3(across.z, 0, -across.x).normalize();
                        double ageA = Math.max(0, time - previous.time());
                        double ageB = Math.max(0, time - current.time());
                        double fadeA = Math.pow(Math.clamp(1 - ageA / LIFETIME, 0, 1), 1.4);
                        double fadeB = Math.pow(Math.clamp(1 - ageB / LIFETIME, 0, 1), 1.4);
                        double widthA = (.12 + .035 * (1 - Math.abs(lane))) * fadeA;
                        double widthB = (.12 + .035 * (1 - Math.abs(lane))) * fadeB;
                        Vec3 liftA = new Vec3(0, Math.sin(ageA * .28 + lane) * .025, 0);
                        Vec3 liftB = new Vec3(0, Math.sin(ageB * .28 + lane) * .025, 0);
                        Vec3 a = previous.position().add(liftA).subtract(camera);
                        Vec3 b = current.position().add(liftB).subtract(camera);
                        AerMesh.quad(out, pose, 0x91C7D9, fadeA * .24, fadeA * .22,
                            fadeB * .16, fadeB * .19,
                            a.subtract(across.scale(widthA)), a.add(across.scale(widthA)),
                            b.add(across.scale(widthB)), b.subtract(across.scale(widthB)));
                        Vec3 innerA = a.add(0, .012, 0), innerB = b.add(0, .012, 0);
                        AerMesh.quad(out, pose, 0xD6EDF0, fadeA * .14, fadeA * .14,
                            fadeB * .08, fadeB * .08,
                            innerA.subtract(across.scale(widthA * .12)), innerA.add(across.scale(widthA * .12)),
                            innerB.add(across.scale(widthB * .12)), innerB.subtract(across.scale(widthB * .12)));
                    }
                }
                previous = current;
            }
        }
    }
}
