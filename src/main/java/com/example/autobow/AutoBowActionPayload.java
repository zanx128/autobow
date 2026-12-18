package com.example.autobow;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Pesan dari tombol di klien ke server. action 0 = ON/OFF, action 1 = ganti kecepatan. */
public record AutoBowActionPayload(int action) implements CustomPacketPayload {

    public static final Identifier ID = Identifier.fromNamespaceAndPath("autobow", "action");

    public static final CustomPacketPayload.Type<AutoBowActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, AutoBowActionPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, AutoBowActionPayload::action,
                    AutoBowActionPayload::new
            );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
