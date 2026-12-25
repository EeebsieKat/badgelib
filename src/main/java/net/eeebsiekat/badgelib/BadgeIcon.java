package net.eeebsiekat.badgelib;

import net.minecraft.resources.Identifier;

/** Which character of which font draws an icon. */
public record BadgeIcon(Identifier font, String glyph) { }