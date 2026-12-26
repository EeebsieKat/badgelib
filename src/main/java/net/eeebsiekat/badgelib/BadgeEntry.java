package net.eeebsiekat.badgelib;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record BadgeEntry(Badge badge, boolean shown, boolean titled) {
    public static final Codec<BadgeEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Badge.MAP_CODEC.forGetter(BadgeEntry::badge),
            Codec.BOOL.optionalFieldOf("shown", true).forGetter(BadgeEntry::shown),
            Codec.BOOL.optionalFieldOf("titled", false).forGetter(BadgeEntry::titled)
    ).apply(instance, BadgeEntry::new));

    public static final StreamCodec<ByteBuf, BadgeEntry> STREAM_CODEC = StreamCodec.composite(
            Badge.STREAM_CODEC, BadgeEntry::badge,
            ByteBufCodecs.BOOL, BadgeEntry::shown,
            ByteBufCodecs.BOOL, BadgeEntry::titled,
            BadgeEntry::new);
}