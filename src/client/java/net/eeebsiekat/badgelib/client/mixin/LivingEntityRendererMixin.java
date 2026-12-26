package net.eeebsiekat.badgelib.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.eeebsiekat.badgelib.client.BadgeText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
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
        Vec3 anchor = state.nameTagAttachment;

        if (anchor == null) {
            return;
        }

        boolean score = state.scoreText != null;
        Component badges = state.getData(BadgeText.KEY);

        if (badges != null) {
            double lift = 0.42 + (score ? 0.26 : 0);
            badgelib$line(badges, anchor, 0.5 + lift, 0.05F, state, poseStack, collector, camera);
        }

        Component title = state.getData(BadgeText.TITLE_KEY);

        if (title != null) {
            // Just under the name, a bit smaller than it
            double height = 0.5 - 0.25 - (score ? 0.26 : 0);
            badgelib$line(title, anchor, height, 0.018F, state, poseStack, collector, camera);
        }
    }

    @Unique
    private void badgelib$line(Component text, Vec3 anchor, double height, float scale, LivingEntityRenderState state,
                               PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(anchor.x, anchor.y + height, anchor.z);
        poseStack.rotate(camera.orientation);
        poseStack.scale(scale, -scale, scale);

        float x = -Minecraft.getInstance().font.width(text) / 2.0F;
        collector.submitText(poseStack, x, 0, text.getVisualOrderText(), false,
                state.isDiscrete ? Font.DisplayMode.NORMAL : Font.DisplayMode.SEE_THROUGH,
                state.lightCoords, 0xFFFFFFFF, 0, 0);
        poseStack.popPose();
    }
}