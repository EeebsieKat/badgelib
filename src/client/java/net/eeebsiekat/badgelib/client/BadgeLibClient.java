package net.eeebsiekat.badgelib.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.eeebsiekat.badgelib.BadgeLib;

public class BadgeLibClient implements ClientModInitializer {
    private static KeyMapping open;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(BadgeLib.MOD_ID, "badges"));
        open = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.badgelib.open", InputConstants.KEY_B, category));
        ClientTickEvents.END_CLIENT_TICK.register(BadgeLibClient::tick);
    }

    private static void tick(Minecraft client) {
        while (open.consumeClick()) {
            if (client.player != null && client.gui.screen() == null) {
                client.gui.setScreen(new BadgesScreen());
            }
        }
    }
}