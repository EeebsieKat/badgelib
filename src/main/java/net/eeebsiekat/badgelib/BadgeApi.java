package net.eeebsiekat.badgelib;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public final class BadgeApi {
    public static final int MAX = 5;

    private static final Map<Identifier, BadgeIcon> ICONS = new HashMap<>();
    private static final List<Function<Entity, @Nullable Badge>> LEADING = new ArrayList<>();

    /** Call from your main initializer, so both client and server know the icon. */
    public static void registerIcon(Identifier id, Identifier font, char glyph) {
        if (ICONS.putIfAbsent(id, new BadgeIcon(font, String.valueOf(glyph))) != null) {
            throw new IllegalStateException("Badge icon registered twice: " + id);
        }
    }

    public static @Nullable BadgeIcon icon(Identifier id) {
        return ICONS.get(id);
    }

    /**
     * A computed badge that always comes before stored ones. Return null to show nothing.
     * It runs on both sides, so only read data that is synced to clients.
     */
    public static void addLeading(Function<Entity, @Nullable Badge> provider) {
        LEADING.add(provider);
    }

    /** Everything that should be shown for an entity, in order. */
    public static List<Badge> visible(Entity entity) {
        List<Badge> result = leading(entity);
        result.addAll(stored(entity));
        return List.copyOf(result.subList(0, Math.min(MAX, result.size())));
    }

    public static List<Badge> stored(Entity entity) {
        return entity.getAttachedOrElse(BadgeLib.BADGES, List.of());
    }

    public static boolean has(Entity entity, Identifier icon) {
        return stored(entity).stream().anyMatch(badge -> badge.icon().equals(icon));
    }

    /** Adds or recolors a badge. Returns false if there's no free slot. */
    public static boolean add(Entity entity, Badge badge) {
        List<Badge> badges = new ArrayList<>(stored(entity));

        for (int i = 0; i < badges.size(); i++) {
            if (badges.get(i).icon().equals(badge.icon())) {
                badges.set(i, badge);
                entity.setAttached(BadgeLib.BADGES, List.copyOf(badges));
                return true;
            }
        }

        if (badges.size() + leading(entity).size() >= MAX) {
            return false;
        }

        badges.add(badge);
        entity.setAttached(BadgeLib.BADGES, List.copyOf(badges));
        return true;
    }

    public static void remove(Entity entity, Identifier icon) {
        List<Badge> badges = new ArrayList<>(stored(entity));
        badges.removeIf(badge -> badge.icon().equals(icon));
        entity.setAttached(BadgeLib.BADGES, List.copyOf(badges));
    }

    public static void clear(Entity entity) {
        entity.setAttached(BadgeLib.BADGES, List.of());
    }

    private static List<Badge> leading(Entity entity) {
        List<Badge> result = new ArrayList<>();

        for (Function<Entity, @Nullable Badge> provider : LEADING) {
            Badge badge = provider.apply(entity);

            if (badge != null) {
                result.add(badge);
            }
        }

        return result;
    }
}