package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.weaverlib.angel.Angels;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import dev.weaverlib.client.ShackleChainPhysics.Point;

/** Four independent, world-space chain simulations attached to the actual animated player limbs. */
final class AngelShackles extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("weaverlib", "textures/entity/angel_shackles.png");
    private static final RenderType LAYER=RenderType.entityCutoutNoCull(TEXTURE);
    private static final Quaternionf ODD_LINK=new Quaternionf().rotationZ((float)(Math.PI/2));
    private static final Point STILL_AIR=new Point(0,0,0);
    private final PoseStack chainPose=new PoseStack();
    private final Matrix3f frame=new Matrix3f();
    private final Quaternionf rotation=new Quaternionf();
    private final Vector3f normalVector=new Vector3f(),upVector=new Vector3f(),tangentVector=new Vector3f(),transformed=new Vector3f();
    private long lastCleanup=Long.MIN_VALUE;
    private final ModelPart cuff;
    private final ModelPart[] links = new ModelPart[6];
    private final Map<UUID, State> states = new HashMap<>();
    private Object world;

    private static final class State {
        final ShackleChainPhysics[] chains = new ShackleChainPhysics[4];
        final Point[][] normals = new Point[4][ShackleChainPhysics.LINKS];
        long tick = Long.MIN_VALUE;
        final double scale;
        final Point[] anchors=new Point[4];
        final ShackleCollisions collisions=new ShackleCollisions();
        AABB terrainBounds;
        long terrainTick=Long.MIN_VALUE;
        State(double scale) {
            this.scale = scale;
            for (int i = 0; i < 4; i++) chains[i] = new ShackleChainPhysics((i < 2 ? .22 : .17) * scale);
        }
    }

    AngelShackles(PlayerRenderer renderer) {
        super(renderer);
        cuff = AngelShackleModel.createBodyLayer().bakeRoot().getChild("Shackle");
        cuff.y = 0;
        links[0] = cuff.getChild("chain");
        for (int i = 1; i < links.length; i++) links[i] = links[i - 1].getChild("chain" + (i + 1));
        for (var link : links) {
            link.x = link.y = link.z = 0;
            link.xRot = link.yRot = link.zRot = 0;
            link.visible = false;
        }
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float swing, float speed, float partial, float age, float yaw, float pitch) {
        if (world != player.level()) { states.clear(); world = player.level(); lastCleanup=Long.MIN_VALUE; }
        if (!Angels.view(player).active() || !Angels.retribution(player) || !player.isAlive() || player.isInvisible()) {
            states.remove(player.getUUID());
            return;
        }
        if (states.size() > 128) states.clear();
        State state = states.computeIfAbsent(player.getUUID(), id -> new State(player.getScale()));
        if (state.scale != player.getScale()) { state = new State(player.getScale()); states.put(player.getUUID(), state); }
        boolean live = PyraWingFire.inWorldPass();
        double time = player.level().getGameTime() + partial;
        boolean simulate=live && state.tick!=player.level().getGameTime();
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var model = getParentModel();
        ModelPart[] limbs = {model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
        Point[] anchors=state.anchors;
        var buffer=buffers.getBuffer(LAYER);
        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        boolean armor = !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        boolean boots = !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
        if(simulate)state.collisions.clearCapsules();
        for (int i = 0; i < 4; i++) {
            boolean arm = i < 2;
            double x = arm ? (i == 0 ? -1 : 1) * (slim ? .5 : 1) / 16.0 : 0;
            pose.pushPose();
            limbs[i].translateAndRotate(pose);
            if(simulate)state.collisions.capsule(point(pose, camera, x, .04, 0), point(pose, camera, x, .70, 0),
                (arm ? armor ? .205 : .145 : boots ? .205 : .15) * player.getScale());
            pose.translate(x, arm ? .60 : .70, 0);
            pose.mulPose(Axis.YP.rotationDegrees(i % 2 == 0 ? -90 : 90));
            double width = arm ? armor ? 1.6 : slim ? 1.04 : 1.18 : boots ? 1.6 : 1.18;
            pose.scale((float) width, 1, (float) (arm && !armor && slim ? 1.18 : width));
            cuff.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
            anchors[i] = point(pose, camera, 0, -.0625, .31);
            if (live && arm) ChainMesh.capture(player, i, new Vec3(anchors[i].x(), anchors[i].y(), anchors[i].z()));
            if (!live) {
                // Inventory/entity previews are in GUI space, so they must not feed the live world solver.
                pose.translate(0, -.0625, .31);
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                for (int n = 0; n < 6; n++) {
                    pose.pushPose();
                    pose.translate(0, 0, (n + .5) * (arm ? .14 : .115));
                    drawLink(links[n], pose, buffer,
                        light, arm ? .14 : .115, arm ? .14 : .115, n);
                    pose.popPose();
                }
            }
            pose.popPose();
        }
        if (!live) return;
        if(simulate){
            pose.pushPose();
            model.body.translateAndRotate(pose);
            state.collisions.capsule(point(pose, camera, 0, .08, 0), point(pose, camera, 0, .65, 0), .26 * player.getScale());
            pose.popPose();
            pose.pushPose();
            model.head.translateAndRotate(pose);
            Point head = point(pose, camera, 0, -.25, 0);
            state.collisions.capsule(head, head, .27 * player.getScale());
            pose.popPose();
            state.tick = player.level().getGameTime();
            AABB required=player.getBoundingBox().inflate(1.8*player.getScale());
            if(state.terrainBounds==null || player.level().getGameTime()-state.terrainTick>=4
                    || !state.terrainBounds.contains(required.minX,required.minY,required.minZ)
                    || !state.terrainBounds.contains(required.maxX,required.maxY,required.maxZ)) {
                state.terrainBounds=required.inflate(.30*player.getScale());
                state.terrainTick=player.level().getGameTime();
                state.collisions.clearBoxes();
                for(var shape:player.level().getBlockCollisions(player,state.terrainBounds))for(var box:shape.toAabbs())
                    state.collisions.box(box.minX,box.minY,box.minZ,box.maxX,box.maxY,box.maxZ);
            }
        }
        // Fixed tick simulation with reusable terrain/body collision storage.
        for (int i = 0; i < 4; i++) {
            var chain = state.chains[i];
            if(simulate)chain.advance(player.level().getGameTime(), anchors[i], STILL_AIR, state.collisions);
            Point root=chain.sample(0,partial);
            Point cuffOffset=root==null?new Point(0,0,0):anchors[i].subtract(root);
            double swingAge = time - dev.weaverlib.angel.RetributionCombat.swing(player);
            boolean mainWrist = i == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 0 : 1);
            double envelope = dev.weaverlib.angel.ChainCombatRules.swing(swingAge);
            if (mainWrist && envelope > .001) {
                Vec3 start = new Vec3(anchors[i].x(), anchors[i].y(), anchors[i].z()).subtract(camera);
                ChainMesh.whip(chainPose, buffers.getBuffer(ChainMesh.layer()), light, start,
                    Vec3.directionFromRotation(0, player.getViewYRot(partial)), swingAge, i == 0 ? 1 : -1);
                continue;
            }
            for (int n = 0; n < ShackleChainPhysics.LINKS; n++) {
                Point a = chain.sample(n,partial), b = chain.sample(n + 1,partial);
                if (a == null || b == null) continue;
                a=a.add(cuffOffset.scale(1-n/(double)ShackleChainPhysics.LINKS));
                b=b.add(cuffOffset.scale(1-(n+1)/(double)ShackleChainPhysics.LINKS));
                Point delta = b.subtract(a);
                double length = delta.length();
                if (length < 1e-6) continue;
                // Undo the player's limb/body transforms: chains keep world gravity during rolls and dives.
                chainPose.pushPose();
                chainPose.translate((a.x() + b.x()) * .5 - camera.x, (a.y() + b.y()) * .5 - camera.y,
                    (a.z() + b.z()) * .5 - camera.z);
                Point tangent=delta.scale(1/length),normal=state.normals[i][n];
                if(normal==null)normal=new Point(1,0,0);
                normal=normal.subtract(tangent.scale(normal.dot(tangent)));
                if(normal.length()<.01) {
                    normal=Math.abs(tangent.x())<.9?new Point(1,0,0):new Point(0,0,1);
                    normal=normal.subtract(tangent.scale(normal.dot(tangent)));
                }
                normal=normal.scale(1/normal.length());state.normals[i][n]=normal;
                Point up=new Point(tangent.y()*normal.z()-tangent.z()*normal.y(),
                    tangent.z()*normal.x()-tangent.x()*normal.z(),tangent.x()*normal.y()-tangent.y()*normal.x());
                frame.setColumn(0,normalVector.set((float)normal.x(),(float)normal.y(),(float)normal.z()))
                    .setColumn(1,upVector.set((float)up.x(),(float)up.y(),(float)up.z()))
                    .setColumn(2,tangentVector.set((float)tangent.x(),(float)tangent.y(),(float)tangent.z()));
                chainPose.mulPose(rotation.setFromNormalized(frame));
                drawLink(links[n], chainPose, buffer, light, (i<2?.165:.135)*state.scale, length, n);
                chainPose.popPose();
            }
        }
        long now=player.level().getGameTime();
        if(lastCleanup==Long.MIN_VALUE || now-lastCleanup>=20) {
            states.keySet().removeIf(id -> player.level().getPlayerByUUID(id)==null);
            lastCleanup=now;
        }
    }

    private static void drawLink(ModelPart link, PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer,
            int light, double width, double length, int n) {
        if((n&1)!=0)pose.mulPose(ODD_LINK);
        pose.scale((float) (width / .235), (float) (width / .235), (float) (length / .235));
        pose.translate(0, .03125, -.140625);
        link.visible = true;
        link.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
        link.visible = false;
    }

    private Point point(PoseStack pose, Vec3 camera, double x, double y, double z) {
        Vector3f p = pose.last().pose().transformPosition((float) x, (float) y, (float) z, transformed);
        return new Point(p.x + camera.x, p.y + camera.y, p.z + camera.z);
    }

}
