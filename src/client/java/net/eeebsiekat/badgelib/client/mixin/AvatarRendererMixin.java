package net.eeebsiekat.badgelib.client.mixin;

import net.eeebsiekat.badgelib.client.BadgeText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

@Mixin(AvatarRenderer.class)
abstract class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void badgelib$addBadges(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        state.setData(BadgeText.KEY, state.nameTag == null ? null : BadgeText.build(entity));
        state.setData(BadgeText.TITLE_KEY, state.nameTag == null ? null : BadgeText.title(entity));
    }
}