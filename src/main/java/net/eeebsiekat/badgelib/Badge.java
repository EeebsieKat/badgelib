package net.eeebsiekat.badgelib;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record Badge(Identifier icon, int color, String title) {
    public static final int MAX_TITLE = 48;

    public Badge {
        title = title == null ? "" : title;

        if (title.length() > MAX_TITLE) {
            title = title.substring(0, MAX_TITLE);
        }
    }

    public Badge(Identifier icon, int color) {
        this(icon, color, "");
    }

    public boolean is(Identifier icon, String title) {
        return this.icon.equals(icon) && this.title.equals(title);
    }

    public static final MapCodec<Badge> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("icon").forGetter(Badge::icon),
            Codec.INT.fieldOf("color").forGetter(Badge::color),
            Codec.STRING.optionalFieldOf("title", "").forGetter(Badge::title)
    ).apply(instance, Badge::new));

    public static final Codec<Badge> CODEC = MAP_CODEC.codec();

    public static final StreamCodec<ByteBuf, Badge> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, Badge::icon,
            ByteBufCodecs.INT, Badge::color,
            ByteBufCodecs.STRING_UTF8, Badge::title,
            Badge::new);
}