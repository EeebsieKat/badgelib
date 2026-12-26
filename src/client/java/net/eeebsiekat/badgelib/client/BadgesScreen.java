package net.eeebsiekat.badgelib.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.eeebsiekat.badgelib.BadgeActionPayload;
import net.eeebsiekat.badgelib.BadgeApi;
import net.eeebsiekat.badgelib.BadgeEntry;

public class BadgesScreen extends Screen {
    private static final int ROW = 22;
    private static final int TOP = 44;

    private List<BadgeEntry> entries = List.of();
    private int scroll;

    public BadgesScreen() {
        super(Component.literal("Your Badges"));
    }

    private int rows() {
        return Math.max(1, (height - TOP - 32) / ROW);
    }

    @Override
    protected void init() {
        entries = BadgeApi.entries(Minecraft.getInstance().player);
        scroll = Math.clamp(scroll, 0, Math.max(0, entries.size() - rows()));
        int left = width / 2 - 140;

        for (int i = 0; i < rows() && scroll + i < entries.size(); i++) {
            BadgeEntry entry = entries.get(scroll + i);
            int y = TOP + i * ROW;

            addRenderableWidget(Button.builder(Component.literal(entry.shown() ? "Shown" : "Hidden"),
                            pressed -> send(entry, false))
                    .bounds(left + 176, y, 50, 20)
                    .build());

            Button title = Button.builder(Component.literal(entry.titled() ? "Worn" : "Wear title"),
                            pressed -> send(entry, true))
                    .bounds(left + 230, y, 66, 20)
                    .build();
            title.active = !entry.badge().title().isEmpty();
            addRenderableWidget(title);
        }

        addRenderableWidget(Button.builder(Component.literal("Done"), pressed -> onClose())
                .bounds(width / 2 - 50, height - 26, 100, 20)
                .build());
    }

    private void send(BadgeEntry entry, boolean title) {
        ClientPlayNetworking.send(new BadgeActionPayload(entry.badge().icon(), entry.badge().title(), title));
    }

    @Override
    public void tick() {
        if (!entries.equals(BadgeApi.entries(Minecraft.getInstance().player))) {
            rebuildWidgets();
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        scroll -= (int) Math.signum(scrollY);
        rebuildWidgets();
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int left = width / 2 - 140;
        int shown = BadgeApi.visible(Minecraft.getInstance().player).size();

        graphics.text(font, title, width / 2 - font.width(title) / 2, 14, 0xFFFFFFFF, true);
        String count = "Showing " + shown + "/" + BadgeApi.MAX;
        graphics.text(font, count, width / 2 - font.width(count) / 2, 28, 0xFFAAAAAA, true);

        if (entries.isEmpty()) {
            String none = "No badges yet";
            graphics.text(font, none, width / 2 - font.width(none) / 2, TOP + 8, 0xFF888888, true);
        }

        for (int i = 0; i < rows() && scroll + i < entries.size(); i++) {
            BadgeEntry entry = entries.get(scroll + i);
            int y = TOP + i * ROW + 6;
            Component icon = BadgeText.build(List.of(entry.badge()));

            if (icon != null) {
                graphics.text(font, icon, left, y, 0xFFFFFFFF, false);
            }

            boolean untitled = entry.badge().title().isEmpty();
            String text = untitled ? "(no title)" : font.plainSubstrByWidth(entry.badge().title(), 150);
            graphics.text(font, text, left + 18, y,
                    untitled ? 0xFF888888 : 0xFF000000 | entry.badge().color(), true);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}