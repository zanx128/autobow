package com.example.autobow;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoBowMod implements ModInitializer {

    @Override
    public void onInitialize() {
        AutoBowSettings.load();

        PayloadTypeRegistry.serverboundPlay().register(AutoBowActionPayload.TYPE, AutoBowActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AutoBowActionPayload.TYPE,
                (payload, context) -> AutoBowPlayers.handle(context.player(), payload.action()));

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("autobow")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            int t = AutoBowSettings.getTicks();
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "Auto Bow bawaan: menembak tiap " + t + " tick (" + describe(t) + "). "
                                            + "Ubah dengan /autobow <" + AutoBowSettings.MIN_TICKS
                                            + "-" + AutoBowSettings.MAX_TICKS + ">"), false);
                            return 1;
                        })
                        .then(Commands.argument("ticks",
                                        IntegerArgumentType.integer(AutoBowSettings.MIN_TICKS, AutoBowSettings.MAX_TICKS))
                                .executes(ctx -> {
                                    int t = IntegerArgumentType.getInteger(ctx, "ticks");
                                    AutoBowSettings.setTicks(t);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "Auto Bow bawaan diatur ke " + t + " tick (" + describe(t) + ")"), true);
                                    return 1;
                                }))));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isUsingItem()) continue;
                if (!AutoBowPlayers.isEnabled(player.getUUID())) continue;

                ItemStack bow = player.getUseItem();
                if (!bow.is(Items.BOW)) continue;
                if (player.getTicksUsingItem() < AutoBowPlayers.getTicks(player.getUUID())) continue;
                if (player.getProjectile(bow).isEmpty()) continue;

                InteractionHand hand = player.getUsedItemHand();
                player.releaseUsingItem();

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
