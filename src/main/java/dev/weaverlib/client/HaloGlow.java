package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.weaverlib.client.AngelMesh;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

final class HaloGlow {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"weaverlib", (String)"textures/entity/angels_halo.png");
    private static final List<Edge> EDGES = HaloGlow.createEdges();

    private HaloGlow() {
    }

    static RenderType body() {
        return Body.TYPE;
    }

    static void render(VertexConsumer vertexConsumer, PoseStack.Pose pose) {
        for (Edge edge : EDGES) {
            AngelMesh.quad((VertexConsumer)vertexConsumer, (PoseStack.Pose)pose, (int)16758334, (float)0.2f, (float)0.0f, (float)0.0f, (float)0.2f, (Vec3)edge.a, (Vec3)edge.b, (Vec3)edge.c, (Vec3)edge.d);
        }
    }

    private static List<Edge> createEdges() {
        ArrayList<Edge> arrayList = new ArrayList<Edge>(96);
        HaloGlow.box(arrayList, -9.0, -2.0, -8.0, 2.0, 2.0, 16.0);
        HaloGlow.box(arrayList, 7.0, -2.0, -8.0, 2.0, 2.0, 16.0);
        HaloGlow.box(arrayList, -7.0, -2.0, 7.0, 14.0, 2.0, 2.0);
        HaloGlow.box(arrayList, -7.0, -2.0, -9.0, 14.0, 2.0, 2.0);
        return List.copyOf(arrayList);
    }

    private static void box(List<Edge> list, double d, double d2, double d3, double d4, double d5, double d6) {
        Vec3 vec3 = new Vec3(d / 16.0, d2 / 16.0, d3 / 16.0);
        Vec3 vec32 = new Vec3(d4 / 16.0, 0.0, 0.0);
        Vec3 vec33 = new Vec3(0.0, d5 / 16.0, 0.0);
        Vec3 vec34 = new Vec3(0.0, 0.0, d6 / 16.0);
        HaloGlow.face(list, vec3, vec32, vec34);
        HaloGlow.face(list, vec3.add(vec33), vec32, vec34);
        HaloGlow.face(list, vec3, vec32, vec33);
        HaloGlow.face(list, vec3.add(vec34), vec32, vec33);
        HaloGlow.face(list, vec3, vec34, vec33);
        HaloGlow.face(list, vec3.add(vec32), vec34, vec33);
    }

    private static void face(List<Edge> list, Vec3 vec3, Vec3 vec32, Vec3 vec33) {
        Vec3 vec34 = vec3.add(vec32);
        Vec3 vec35 = vec34.add(vec33);
        Vec3 vec36 = vec3.add(vec33);
        Vec3 vec37 = vec32.normalize().scale(0.02);
        Vec3 vec38 = vec33.normalize().scale(0.02);
        Vec3 vec39 = vec3.subtract(vec37).subtract(vec38);
        Vec3 vec310 = vec34.add(vec37).subtract(vec38);
        Vec3 vec311 = vec35.add(vec37).add(vec38);
        Vec3 vec312 = vec36.subtract(vec37).add(vec38);
        list.add(new Edge(vec3, vec39, vec310, vec34));
        list.add(new Edge(vec34, vec310, vec311, vec35));
        list.add(new Edge(vec35, vec311, vec312, vec36));
        list.add(new Edge(vec36, vec312, vec39, vec3));
    }

    private static final class Body
    extends RenderType {
        private static final RenderType TYPE = Body.create((String)"weaverlib_halo", (VertexFormat)DefaultVertexFormat.POSITION_TEX_COLOR, (VertexFormat.Mode)VertexFormat.Mode.QUADS, (int)1536, (boolean)false, (boolean)true, (RenderType.CompositeState)RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionTexColorShader)).setTextureState((RenderStateShard.EmptyTextureStateShard)new RenderStateShard.TextureStateShard(TEXTURE, false, false)).setCullState(NO_CULL).setDepthTestState(LEQUAL_DEPTH_TEST).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setWriteMaskState(COLOR_DEPTH_WRITE).setOutputState(MAIN_TARGET).createCompositeState(false));

        private Body() {
            super("weaverlib_halo", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 1536, false, true, () -> {}, () -> {});
        }
    }

    private record Edge(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
    }
}

