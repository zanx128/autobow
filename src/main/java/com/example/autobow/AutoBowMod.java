package com.example.autobow;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Bow biasa jadi auto-fire: selama klik kanan DITAHAN, panah ditembak otomatis
 * setiap kali tarikan sudah cukup, lalu bow langsung ditarik lagi.
 * Semua logika jalan di SERVER, jadi pemain tidak perlu pasang mod ini.
 *
 * Atur kecepatan dengan perintah (khusus OP):   /autobow <3-20>
 *   20 = 1 panah/detik, damage normal.  Makin kecil = makin cepat tapi lebih lemah.
 */
public class AutoBowMod implements ModInitializer {

    @Override
    public void onInitialize() {
        AutoBowSettings.load();

        // ---------- Perintah /autobow ----------
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("autobow")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)) // hanya OP
                        // /autobow  -> lihat nilai sekarang
                        .executes(ctx -> {
                            int t = AutoBowSettings.getTicks();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Auto Bow: menembak tiap " + t + " tick (" + describe(t) + "). "
                                            + "Ubah dengan /autobow <" + AutoBowSettings.MIN_TICKS
                                            + "-" + AutoBowSettings.MAX_TICKS + ">"), false);
                            return 1;
                        })
                        // /autobow <angka>  -> ubah
                        .then(Commands.argument("ticks",
                                        IntegerArgumentType.integer(AutoBowSettings.MIN_TICKS, AutoBowSettings.MAX_TICKS))
                                .executes(ctx -> {
                                    int t = IntegerArgumentType.getInteger(ctx, "ticks");
                                    AutoBowSettings.setTicks(t);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Auto Bow diatur ke " + t + " tick (" + describe(t) + ")"), true);
                                    return 1;
                                }))));

        // ---------- Auto-fire ----------
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            int fireAfter = AutoBowSettings.getTicks();

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isUsingItem()) continue;

                ItemStack bow = player.getUseItem();
                if (!bow.is(Items.BOW)) continue;
                if (player.getTicksUsingItem() < fireAfter) continue;

                // Tidak ada panah -> jangan lakukan apa-apa
                if (player.getProjectile(bow).isEmpty()) continue;

                InteractionHand hand = player.getUsedItemHand();

                // Lepas tembakan (sama persis seperti saat tombol dilepas)
                player.releaseUsingItem();

                // Langsung tarik lagi supaya tembakan berikutnya otomatis
                if (player.getItemInHand(hand).is(Items.BOW)) {
                    player.startUsingItem(hand);
                }
            }
        });
    }

    private static String describe(int ticks) {
        double perSecond = 20.0 / ticks;
        String power = ticks >= 20 ? "damage penuh" : "panah lebih lemah";
        return String.format("%.1f panah/detik, %s", perSecond, power);
    }
}
