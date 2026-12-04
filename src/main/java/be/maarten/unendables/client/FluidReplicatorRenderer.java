package be.maarten.unendables.client;

import be.maarten.unendables.AvailabilityConfig;
import be.maarten.unendables.PerfectedFluidReplicatorBlockEntity;
import be.maarten.unendables.Unendables;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class FluidReplicatorRenderer implements BlockEntityRenderer<PerfectedFluidReplicatorBlockEntity, FluidReplicatorRenderer.State> {
    private static final float HALF_SIZE = 0.25F;
    private static final float DISPLAY_HEIGHT = 1.5F;
    private static final float ROTATION_PERIOD = 160.0F;
    private static final float BOB_PERIOD = 60.0F;
    private static final float BOB_AMPLITUDE = 0.05F;

    public FluidReplicatorRenderer(BlockEntityRendererProvider.Context context) {}

    public static final class State extends BlockEntityRenderState {
        @Nullable TextureAtlasSprite sprite;
        int tint;
        boolean translucent;
        float time;
    }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(PerfectedFluidReplicatorBlockEntity machine, State state, float partialTicks,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(machine, state, partialTicks, cameraPosition, breakProgress);
        state.sprite = null;
        FluidResource fluid = machine.getTemplate();
        if (machine.getLevel() == null || !AvailabilityConfig.isEnabled(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM)
                || !PerfectedFluidReplicatorBlockEntity.validTemplate(fluid)) return;

        var stack = fluid.toStack(PerfectedFluidReplicatorBlockEntity.TEMPLATE_CAPACITY);
        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.getFluid().defaultFluidState());
        state.sprite = model.stillMaterial().sprite();
        state.tint = model.fluidTintSource() == null ? -1 : model.fluidTintSource().colorAsStack(stack);
        state.translucent = model.layer().translucent() || (state.tint >>> 24) < 255;
        int light = LevelRenderer.getLightCoords(machine.getLevel(), machine.getBlockPos().above());
        int emission = Math.clamp(fluid.getFluidType().getLightLevel(stack), 0, 15) << 4;
        state.lightCoords = (light & 0xffff0000) | Math.max(light & 0xffff, emission);
        state.time = Math.floorMod(machine.getLevel().getGameTime(), 480L) + partialTicks;
    }

    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        TextureAtlasSprite sprite = state.sprite;
        if (sprite == null) return;
        float bob = (float) Math.sin(state.time * (2.0 * Math.PI / BOB_PERIOD)) * BOB_AMPLITUDE;
        RenderType renderType = state.translucent ? RenderTypes.entityTranslucentCullItemTarget(sprite.atlasLocation())
                : RenderTypes.entityCutoutCull(sprite.atlasLocation());
        int tint = state.tint;
        int light = state.lightCoords;
        pose.pushPose();
        pose.translate(0.5F, DISPLAY_HEIGHT + bob, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(state.time * 360.0F / ROTATION_PERIOD));
        collector.submitCustomGeometry(pose, renderType, (currentPose, vertices) -> renderCube(currentPose, vertices, sprite, tint, light));
        pose.popPose();
    }

    private static void renderCube(PoseStack.Pose pose, VertexConsumer out, TextureAtlasSprite sprite, int color, int light) {
        float n = -HALF_SIZE, p = HALF_SIZE;
        float u0 = sprite.getU0(), u1 = sprite.getU1(), v0 = sprite.getV0(), v1 = sprite.getV1();
        face(pose, out, color, light, u0, u1, v0, v1, 0, 0, -1, n,n,n, n,p,n, p,p,n, p,n,n);
        face(pose, out, color, light, u0, u1, v0, v1, 0, 0, 1, p,n,p, p,p,p, n,p,p, n,n,p);
        face(pose, out, color, light, u0, u1, v0, v1, 1, 0, 0, p,n,n, p,p,n, p,p,p, p,n,p);
        face(pose, out, color, light, u0, u1, v0, v1, -1, 0, 0, n,n,p, n,p,p, n,p,n, n,n,n);
        face(pose, out, color, light, u0, u1, v0, v1, 0, 1, 0, n,p,n, n,p,p, p,p,p, p,p,n);
        face(pose, out, color, light, u0, u1, v0, v1, 0, -1, 0, n,n,p, n,n,n, p,n,n, p,n,p);
    }

    private static void face(PoseStack.Pose pose, VertexConsumer out, int color, int light, float u0, float u1, float v0, float v1,
            float nx, float ny, float nz, float ax, float ay, float az, float bx, float by, float bz,
            float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(pose, out, color, light, ax, ay, az, u0, v1, nx, ny, nz);
        vertex(pose, out, color, light, bx, by, bz, u0, v0, nx, ny, nz);
        vertex(pose, out, color, light, cx, cy, cz, u1, v0, nx, ny, nz);
        vertex(pose, out, color, light, dx, dy, dz, u1, v1, nx, ny, nz);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, int light,
            float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, nx, ny, nz);
    }

    @Override public AABB getRenderBoundingBox(PerfectedFluidReplicatorBlockEntity machine) {
        BlockPos pos = machine.getBlockPos();
        return new AABB(pos.getX() - 0.5, pos.getY(), pos.getZ() - 0.5,
                pos.getX() + 1.5, pos.getY() + 2.5, pos.getZ() + 1.5);
    }
}
