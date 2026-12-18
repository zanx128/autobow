package com.example.autobow;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Pengaturan tiap pemain (ON/OFF dan kecepatan). Reset kalau server restart. */
public final class AutoBowPlayers {

    // Urutan kecepatan saat tombol kecepatan ditekan (dalam tick, 20 tick = 1 detik)
    private static final int[] SPEEDS = {20, 15, 10, 5};

    private static final Map<UUID, Boolean> ENABLED = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> TICKS = new ConcurrentHashMap<>();

    private AutoBowPlayers() {}

    public static boolean isEnabled(UUID id) {
        return ENABLED.getOrDefault(id, true);
    }

    public static int getTicks(UUID id) {
        int t = TICKS.getOrDefault(id, AutoBowSettings.getTicks());
        return Math.max(AutoBowSettings.MIN_TICKS, t);
    }

    public static void handle(ServerPlayer player, int action) {
        UUID id = player.getUUID();

        if (action == 0) {
            boolean now = !isEnabled(id);
            ENABLED.put(id, now);
            player.sendSystemMessage(Component.literal("Auto Bow: " + (now ? "ON" : "OFF")));

        } else if (action == 1) {
            int current = getTicks(id);
            int index = -1;
            for (int i = 0; i < SPEEDS.length; i++) {
                if (SPEEDS[i] == current) {
                    index = i;
                    break;
                }
            }
            int next = SPEEDS[(index + 1) % SPEEDS.length];
            TICKS.put(id, next);
            player.sendSystemMessage(Component.literal(
                    "Auto Bow kecepatan: " + String.format("%.1f", 20.0 / next) + " panah/detik ("
                            + next + " tick)" + (isEnabled(id) ? "" : " - sedang OFF")));
        }
    }
}
