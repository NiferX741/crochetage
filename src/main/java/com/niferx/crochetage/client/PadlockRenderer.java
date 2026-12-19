package com.niferx.crochetage.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.niferx.crochetage.PadlockSync;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class PadlockRenderer {
    private static final Identifier CLOSED = Identifier.parse("crochetage:textures/block/padlock_closed.png");
    private static final Identifier OPEN = Identifier.parse("crochetage:textures/block/padlock_open.png");
    private static final RenderType CLOSED_TYPE = RenderTypes.entityCutout(CLOSED);
    private static final RenderType OPEN_TYPE = RenderTypes.entityCutout(OPEN);

    private PadlockRenderer() {}

    public static void submitAll(PoseStack poseStack, LevelRenderState levelRenderState, SubmitNodeCollector collector) {
        Level level = Minecraft.getInstance().level;
        if (level == null || ClientPadlocks.states().isEmpty()) {
            return;
        }
        Vec3 camera = levelRenderState.cameraRenderState.pos;
        var iterator = ClientPadlocks.states().entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            BlockPos pos = entry.getKey();
            if (!level.hasChunkAt(pos)) {
                iterator.remove();
                continue;
            }
            BlockState state = level.getBlockState(pos);
            Direction facing = facing(state);
            if (facing == null) {
                continue;
            }
            int light = LightCoordsUtil.getLightCoords(level, pos);
            RenderType renderType = entry.getValue() == PadlockSync.OPEN ? OPEN_TYPE : CLOSED_TYPE;
            poseStack.pushPose();
            poseStack.translate(pos.getX() - camera.x(), pos.getY() - camera.y(), pos.getZ() - camera.z());
            collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> face(pose, buffer, facing, light));
            poseStack.popPose();
        }
    }

    private static Direction facing(BlockState state) {
        if (state.getBlock() instanceof ChestBlock) {
            return state.getValue(ChestBlock.FACING);
        }
        if (state.getBlock() instanceof BarrelBlock) {
            return state.getValue(BarrelBlock.FACING);
        }
        return null;
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, Direction facing, int light) {
        float size = 0.5F;
        float min = 0.5F - size / 2.0F;
        float max = 0.5F + size / 2.0F;
        float low = 0.16F;
        float high = 0.66F;
        float out = 0.03F;
        switch (facing) {
            case SOUTH -> quad(pose, buffer, min, high, 1.0F + out, max, high, 1.0F + out, max, low, 1.0F + out, min, low, 1.0F + out, 0, 0, 1, light);
            case NORTH -> quad(pose, buffer, max, high, -out, min, high, -out, min, low, -out, max, low, -out, 0, 0, -1, light);
            case EAST -> quad(pose, buffer, 1.0F + out, high, max, 1.0F + out, high, min, 1.0F + out, low, min, 1.0F + out, low, max, 1, 0, 0, light);
            case WEST -> quad(pose, buffer, -out, high, min, -out, high, max, -out, low, max, -out, low, min, -1, 0, 0, light);
            case UP -> quad(pose, buffer, min, 1.0F + out, min, max, 1.0F + out, min, max, 1.0F + out, max, min, 1.0F + out, max, 0, 1, 0, light);
            case DOWN -> quad(pose, buffer, min, -out, max, max, -out, max, max, -out, min, min, -out, min, 0, -1, 0, light);
        }
    }

    private static void quad(
        PoseStack.Pose pose,
        VertexConsumer buffer,
        float x0, float y0, float z0,
        float x1, float y1, float z1,
        float x2, float y2, float z2,
        float x3, float y3, float z3,
        int nx, int ny, int nz,
        int light
    ) {
        vertex(pose, buffer, x0, y0, z0, 0.0F, 0.0F, nx, ny, nz, light);
        vertex(pose, buffer, x1, y1, z1, 1.0F, 0.0F, nx, ny, nz, light);
        vertex(pose, buffer, x2, y2, z2, 1.0F, 1.0F, nx, ny, nz, light);
        vertex(pose, buffer, x3, y3, z3, 0.0F, 1.0F, nx, ny, nz, light);
    }

    private static void vertex(
        PoseStack.Pose pose,
        VertexConsumer buffer,
        float x, float y, float z,
        float u, float v,
        int nx, int ny, int nz,
        int light
    ) {
        buffer.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
