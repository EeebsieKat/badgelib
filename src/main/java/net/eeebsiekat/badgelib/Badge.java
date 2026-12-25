package net.eeebsiekat.badgelib;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record Badge(Identifier icon, int color) {
    public static final Codec<Badge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("icon").forGetter(Badge::icon),
            Codec.INT.fieldOf("color").forGetter(Badge::color)
    ).apply(instance, Badge::new));

    public static final StreamCodec<ByteBuf, Badge> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, Badge::icon,
            ByteBufCodecs.INT, Badge::color,
            Badge::new);
}