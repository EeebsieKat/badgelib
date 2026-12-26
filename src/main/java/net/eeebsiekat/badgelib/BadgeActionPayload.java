package net.eeebsiekat.badgelib;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record BadgeActionPayload(Identifier icon, String title, boolean toggleTitle) implements CustomPacketPayload {
    public static final Type<BadgeActionPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(BadgeLib.MOD_ID, "action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BadgeActionPayload> CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, BadgeActionPayload::icon,
            ByteBufCodecs.STRING_UTF8, BadgeActionPayload::title,
            ByteBufCodecs.BOOL, BadgeActionPayload::toggleTitle,
            BadgeActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}