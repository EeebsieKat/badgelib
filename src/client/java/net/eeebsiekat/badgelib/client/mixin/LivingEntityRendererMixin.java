package net.eeebsiekat.badgelib.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.eeebsiekat.badgelib.client.BadgeText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
    private void badgelib$submitBadges(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        Component badges = state.getData(BadgeText.KEY);
        Vec3 anchor = state.nameTagAttachment;

        if (badges == null || anchor == null) {
            return;
        }

        int extraLines = state.scoreText != null ? 1 : 0;
        double lift = 0.42 + extraLines * 0.26;
        float scale = 0.025F * 2.0F; // Name tag size, doubled.

        poseStack.pushPose();
        poseStack.translate(anchor.x, anchor.y + 0.5 + lift, anchor.z);
        poseStack.rotate(camera.orientation); // Always face the camera.
        poseStack.scale(scale, -scale, scale);

        float x = -Minecraft.getInstance().font.width(badges) / 2.0F;

        collector.submitText(poseStack, x, 0, badges.getVisualOrderText(),
                false, // Drop shadow
                state.isDiscrete ? Font.DisplayMode.NORMAL : Font.DisplayMode.SEE_THROUGH,
                state.lightCoords,
                0xFFFFFFFF, // Base color; each badge sets its own
                0, // Background: none
                0); // Outline: none

        poseStack.popPose();
    }
}