package net.eeebsiekat.badgelib;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class BadgeLib implements ModInitializer {
    public static final String MOD_ID = "badgelib";

    static final AttachmentType<List<BadgeEntry>> BADGES = AttachmentRegistry.<List<BadgeEntry>>create(
            Identifier.fromNamespaceAndPath(MOD_ID, "badges"),
            builder -> builder
                    .persistent(BadgeEntry.CODEC.listOf())
                    .copyOnDeath()
                    .syncWith(BadgeEntry.STREAM_CODEC.apply(ByteBufCodecs.list(BadgeApi.MAX_OWNED)),
                            AttachmentSyncPredicate.all()));

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(BadgeActionPayload.TYPE, BadgeActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(BadgeActionPayload.TYPE,
                (payload, context) -> act(context.player(), payload));
    }

    private static void act(ServerPlayer player, BadgeActionPayload action) {
        if (action.toggleTitle()) {
            BadgeApi.toggleTitle(player, action.icon(), action.title());
            return;
        }

        for (BadgeEntry entry : BadgeApi.entries(player)) {
            if (entry.badge().is(action.icon(), action.title())) {
                if (!BadgeApi.setShown(player, action.icon(), action.title(), !entry.shown())) {
                    player.sendOverlayMessage(Component.literal("Hide another badge first"));
                }

                return;
            }
        }
    }
}