package com.example.autobow;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Bagian di komputer pemain: dua tombol (bisa diganti di Options > Controls > Key Binds). */
public class AutoBowClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autobow", "keys"));

        // Tombol B = ON / OFF
        KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autobow.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));

        // Tombol V = ganti kecepatan
        KeyMapping speedKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autobow.speed", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                send(client, 0);
            }
            while (speedKey.consumeClick()) {
                send(client, 1);
            }
        });
    }

    private static void send(Minecraft client, int action) {
        if (client.player == null) return;

        if (ClientPlayNetworking.canSend(AutoBowActionPayload.TYPE)) {
            ClientPlayNetworking.send(new AutoBowActionPayload(action));
        } else {
            client.player.sendSystemMessage(Component.literal("Auto Bow tidak terpasang di server ini."));
        }
    }
}
