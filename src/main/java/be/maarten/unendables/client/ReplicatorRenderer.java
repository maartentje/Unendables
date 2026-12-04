package be.maarten.unendables.client;

import be.maarten.unendables.BlockGeneratorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class ReplicatorRenderer implements BlockEntityRenderer<BlockGeneratorBlockEntity, ReplicatorRenderer.State> {
    private static final float SCALE = 0.5F;
    private static final float ROTATION_PERIOD = 160.0F;
    private static final float BOB_PERIOD = 60.0F;
    private static final float BOB_AMPLITUDE = 0.05F;
    private static final float DISPLAY_HEIGHT = 1.5F;
    private final ItemModelResolver itemModels;

    public ReplicatorRenderer(BlockEntityRendererProvider.Context context) {
        itemModels = context.itemModelResolver();
    }

    public static final class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        float time;
    }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(BlockGeneratorBlockEntity generator, State state, float partialTicks,
            Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(generator, state, partialTicks, cameraPosition, breakProgress);
        ItemStack template = generator.template.getItem(0);
        if (generator.getLevel() == null || !BlockGeneratorBlockEntity.validTemplate(template, generator.isPerfected())) return;
        state.lightCoords = LevelRenderer.getLightCoords(generator.getLevel(), generator.getBlockPos().above());
        state.time = Math.floorMod(generator.getLevel().getGameTime(), 480L) + partialTicks;
        itemModels.updateForTopItem(state.item, template, ItemDisplayContext.FIXED, generator.getLevel(), null, (int) generator.getBlockPos().asLong());
    }

    @Override public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;
        float bob = (float) Math.sin(state.time * (2.0 * Math.PI / BOB_PERIOD)) * BOB_AMPLITUDE;
        pose.pushPose();
        pose.translate(0.5F, DISPLAY_HEIGHT + bob, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(state.time * 360.0F / ROTATION_PERIOD));
        pose.scale(SCALE, SCALE, SCALE);
        state.item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    @Override public AABB getRenderBoundingBox(BlockGeneratorBlockEntity generator) {
        BlockPos pos = generator.getBlockPos();
        return new AABB(pos.getX() - 0.5, pos.getY(), pos.getZ() - 0.5,
                pos.getX() + 1.5, pos.getY() + 2.5, pos.getZ() + 1.5);
    }
}
