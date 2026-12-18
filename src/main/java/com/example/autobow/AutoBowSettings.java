package com.example.autobow;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Menyimpan kecepatan ke file config/autobow.properties
 * supaya tetap tersimpan setelah server/game di-restart.
 */
public final class AutoBowSettings {

    public static final int MIN_TICKS = 3;
    public static final int MAX_TICKS = 20;
    private static final int DEFAULT_TICKS = 20;

    private static volatile int fireAfterTicks = DEFAULT_TICKS;

    private AutoBowSettings() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("autobow.properties");
    }

    public static int getTicks() {
        return fireAfterTicks;
    }

    public static void setTicks(int ticks) {
        fireAfterTicks = Math.max(MIN_TICKS, Math.min(MAX_TICKS, ticks));
        save();
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            save();
            return;
        }
        try (InputStream in = Files.newInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            int v = Integer.parseInt(p.getProperty("fire_after_ticks", String.valueOf(DEFAULT_TICKS)).trim());
            fireAfterTicks = Math.max(MIN_TICKS, Math.min(MAX_TICKS, v));
        } catch (IOException | NumberFormatException e) {
            fireAfterTicks = DEFAULT_TICKS;
        }
    }

    private static void save() {
        try {
            Files.createDirectories(file().getParent());
            Properties p = new Properties();
            p.setProperty("fire_after_ticks", String.valueOf(fireAfterTicks));
            try (OutputStream out = Files.newOutputStream(file())) {
                p.store(out, "Auto Bow - 20 = 1 panah/detik (damage penuh), makin kecil = makin cepat tapi lebih lemah");
            }
        } catch (IOException ignored) {
        }
    }
}
