package com.abnosy.footballmod;

import com.abnosy.footballmod.entity.FootballEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class BallRenderer extends EntityRenderer<FootballEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(FootballMod.MODID, "textures/entity/ball.png");
    private static final int STACKS = 12, SLICES = 24;
    private static final float RADIUS = 0.25F;

    public BallRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.25F;
    }

    @Override
    public void render(FootballEntity ball, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0.0D, RADIUS, 0.0D);
        pose.mulPose(ball.rolling);
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (int i = 0; i < STACKS; i++) {
            for (int j = 0; j < SLICES; j++) {
                vertex(out, pose, i, j, light);
                vertex(out, pose, i + 1, j, light);
                vertex(out, pose, i + 1, j + 1, light);
                vertex(out, pose, i, j + 1, light);
            }
        }
        pose.popPose();
        super.render(ball, yaw, partial, pose, buffers, light);
    }

    private static void vertex(VertexConsumer out, PoseStack pose, int i, int j, int light) {
        float u = (float) j / SLICES, v = (float) i / STACKS;
        double theta = v * Math.PI, phi = u * Math.PI * 2;
        float x = (float) (Math.sin(theta) * Math.cos(phi));
        float y = (float) Math.cos(theta);
        float z = (float) (Math.sin(theta) * Math.sin(phi));
        out.vertex(pose.last().pose(), x * RADIUS, y * RADIUS, z * RADIUS)
                .color(255, 255, 255, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light).normal(pose.last().normal(), x, y, z).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(FootballEntity ball) { return TEXTURE; }
}
