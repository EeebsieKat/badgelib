package net.eeebsiekat.badgelib.client;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.eeebsiekat.badgelib.Badge;
import net.eeebsiekat.badgelib.BadgeApi;
import net.eeebsiekat.badgelib.BadgeIcon;

public final class BadgeText {
    public static final RenderStateDataKey<Component> KEY = RenderStateDataKey.create(() -> "Badges");

    public static final RenderStateDataKey<Component> TITLE_KEY = RenderStateDataKey.create(() -> "Badge title");

    public static @Nullable Component title(Entity entity) {
        Badge badge = BadgeApi.title(entity);
        return badge == null ? null
                : Component.literal(badge.title()).withStyle(Style.EMPTY.withColor(badge.color()));
    }

    public static @Nullable Component build(Entity entity) {
        return build(BadgeApi.visible(entity));
    }

    public static @Nullable Component build(List<Badge> badges) {
        MutableComponent result = Component.empty();

        for (Badge badge : badges) {
            BadgeIcon icon = BadgeApi.icon(badge.icon());

            if (icon != null) {
                Style style = Style.EMPTY.withFont(new FontDescription.Resource(icon.font()))
                        .withColor(badge.color());
                result.append(Component.literal(icon.glyph()).withStyle(style));
            }
        }

        return result.getSiblings().isEmpty() ? null : result;
    }
}