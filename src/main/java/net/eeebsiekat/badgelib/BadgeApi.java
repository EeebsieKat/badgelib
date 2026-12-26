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
    public static final int MAX_OWNED = 128;

    private static final Map<Identifier, BadgeIcon> ICONS = new HashMap<>();
    private static final List<Function<Entity, @Nullable Badge>> LEADING = new ArrayList<>();

    public static void registerIcon(Identifier id, Identifier font, char glyph) {
        if (ICONS.putIfAbsent(id, new BadgeIcon(font, String.valueOf(glyph))) != null) {
            throw new IllegalStateException("Badge icon registered twice: " + id);
        }
    }

    public static @Nullable BadgeIcon icon(Identifier id) {
        return ICONS.get(id);
    }

    public static void addLeading(Function<Entity, @Nullable Badge> provider) {
        LEADING.add(provider);
    }

    public static List<Badge> visible(Entity entity) {
        List<Badge> result = leading(entity);

        for (BadgeEntry entry : entries(entity)) {
            if (entry.shown()) {
                result.add(entry.badge());
            }
        }

        return List.copyOf(result.subList(0, Math.min(MAX, result.size())));
    }

    public static List<BadgeEntry> entries(Entity entity) {
        return entity.getAttachedOrElse(BadgeLib.BADGES, List.of());
    }

    public static List<Badge> stored(Entity entity) {
        return entries(entity).stream().map(BadgeEntry::badge).toList();
    }

    public static @Nullable Badge title(Entity entity) {
        for (BadgeEntry entry : entries(entity)) {
            if (entry.titled() && !entry.badge().title().isEmpty()) {
                return entry.badge();
            }
        }

        return null;
    }

    public static boolean has(Entity entity, Identifier icon) {
        return stored(entity).stream().anyMatch(badge -> badge.icon().equals(icon));
    }

    public static boolean has(Entity entity, Identifier icon, String title) {
        return stored(entity).stream().anyMatch(badge -> badge.is(icon, title));
    }

    public static boolean add(Entity entity, Badge badge) {
        List<BadgeEntry> entries = new ArrayList<>(entries(entity));

        for (int i = 0; i < entries.size(); i++) {
            BadgeEntry entry = entries.get(i);

            if (entry.badge().is(badge.icon(), badge.title())) {
                entries.set(i, new BadgeEntry(badge, entry.shown(), entry.titled()));
                save(entity, entries);
                return true;
            }
        }

        if (entries.size() >= MAX_OWNED) {
            return false;
        }

        boolean shown = leading(entity).size() + shownCount(entries) < MAX;
        boolean titled = !badge.title().isEmpty()
                && entries.stream().allMatch(entry -> entry.badge().title().isEmpty());
        entries.add(new BadgeEntry(badge, shown, titled));
        save(entity, entries);
        return true;
    }

    public static boolean setShown(Entity entity, Identifier icon, String title, boolean shown) {
        List<BadgeEntry> entries = new ArrayList<>(entries(entity));

        for (int i = 0; i < entries.size(); i++) {
            BadgeEntry entry = entries.get(i);

            if (entry.badge().is(icon, title) && entry.shown() != shown) {
                if (shown && leading(entity).size() + shownCount(entries) >= MAX) {
                    return false;
                }

                entries.set(i, new BadgeEntry(entry.badge(), shown, entry.titled()));
                save(entity, entries);
                break;
            }
        }

        return true;
    }

    public static void toggleTitle(Entity entity, Identifier icon, String title) {
        if (title.isEmpty() || !has(entity, icon, title)) {
            return;
        }

        save(entity, entries(entity).stream()
                .map(entry -> new BadgeEntry(entry.badge(), entry.shown(),
                        entry.badge().is(icon, title) && !entry.titled()))
                .toList());
    }

    public static void remove(Entity entity, Identifier icon) {
        save(entity, entries(entity).stream()
                .filter(entry -> !entry.badge().icon().equals(icon))
                .toList());
    }

    public static void remove(Entity entity, Identifier icon, String title) {
        save(entity, entries(entity).stream()
                .filter(entry -> !entry.badge().is(icon, title))
                .toList());
    }

    public static void clear(Entity entity) {
        save(entity, List.of());
    }

    private static void save(Entity entity, List<BadgeEntry> entries) {
        entity.setAttached(BadgeLib.BADGES, List.copyOf(entries));
    }

    private static long shownCount(List<BadgeEntry> entries) {
        return entries.stream().filter(BadgeEntry::shown).count();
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