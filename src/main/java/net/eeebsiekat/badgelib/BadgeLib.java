package net.eeebsiekat.badgelib;

import java.util.List;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public class BadgeLib implements ModInitializer {
    public static final String MOD_ID = "badgelib";

    static final AttachmentType<List<Badge>> BADGES = AttachmentRegistry.<List<Badge>>create(
            Identifier.fromNamespaceAndPath(MOD_ID, "badges"),
            builder -> builder
                    .persistent(Badge.CODEC.listOf())
                    .copyOnDeath()
                    .syncWith(Badge.STREAM_CODEC.apply(ByteBufCodecs.list(BadgeApi.MAX)),
                            AttachmentSyncPredicate.all()));

    @Override
    public void onInitialize() {
        // Loading this class registers the attachment.
    }
}