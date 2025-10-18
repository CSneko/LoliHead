package org.cneko.lolihead.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.cneko.lolihead.client.LoliHeadConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
    private static final float BASE_HEAD_SCALE = 1.0f; // 头部基础大小

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
    private void beforeRender(AbstractClientPlayer player, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci) {
        LoliHeadConfig config = LoliHeadConfig.getConfig();
        if (!config.enable) return;

        float scale = player.getScale();
        poseStack.pushPose();

        PlayerModel<?> model = ((PlayerRenderer)(Object)this).getModel();

        if (scale < 1f) {
            // 当玩家缩小（scale < 1）时
            if (config.algorithm.enable) {
                // 动态算法模式：整体缩小，头部补偿放大
                float inverseScale = 1f / scale; // 整体缩小的倒数
                float headScale = BASE_HEAD_SCALE * inverseScale;
                applyHeadScale(model, headScale);
                poseStack.scale(scale, scale, scale); // 整体缩小模型
            } else {
                // 自定义缩放模式：仅修改头部
                applyHeadScale(model, config.custom_head_scale.xScale,
                        config.custom_head_scale.yScale,
                        config.custom_head_scale.zScale);
            }
        } else if (scale > 1f && config.enable_when_scale_more_than_1) {
            // 当玩家放大（scale > 1）时：使用自定义头部缩放 + 整体缩小
            applyHeadScale(model, config.custom_head_scale.xScale,
                    config.custom_head_scale.yScale,
                    config.custom_head_scale.zScale);
            poseStack.scale(1f / scale, 1f / scale, 1f / scale); // 整体缩小模型
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("TAIL"))
    private void afterRender(AbstractClientPlayer player, float f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, CallbackInfo ci) {
        LoliHeadConfig config = LoliHeadConfig.getConfig();
        if (!config.enable) return;

        poseStack.popPose();
        resetModelScales(((PlayerRenderer)(Object)this).getModel());
    }


    // === 辅助方法 ===
    @Unique
    private void applyHeadScale(PlayerModel<?> model, float scale) {
        model.head.xScale = model.head.yScale = model.head.zScale = scale;
        model.hat.xScale = model.hat.yScale = model.hat.zScale = scale;
    }

    @Unique
    private void applyHeadScale(PlayerModel<?> model, float x, float y, float z) {
        model.head.xScale = x; model.head.yScale = y; model.head.zScale = z;
        model.hat.xScale = x; model.hat.yScale = y; model.hat.zScale = z;
    }

    @Unique
    private void resetModelScales(PlayerModel<?> model) {
        // 重置头部
        applyHeadScale(model, 1f);

        // 重置身体
        model.body.xScale = model.body.yScale = model.body.zScale = 1f;
        model.leftArm.xScale = model.rightArm.xScale = 1f;
        model.leftLeg.xScale = model.rightLeg.xScale = 1f;
    }
}
