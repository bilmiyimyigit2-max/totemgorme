package com.totemgorme;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.List;

public class TotemGorme implements ModInitializer {
    public static final Identifier SYNC_ID = new Identifier("totem-gorme", "totem_counts");
    public static final int SYNC_INTERVAL_TICKS = 20;
    public static final int MAX_ENTRIES = 4096;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % SYNC_INTERVAL_TICKS != 0) {
                return;
            }
            List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
            if (players.isEmpty() || players.size() > MAX_ENTRIES) {
                return;
            }
            int[] counts = new int[players.size()];
            for (int i = 0; i < counts.length; i++) {
                counts[i] = TotemCounter.countInInventory(players.get(i));
            }
            for (ServerPlayerEntity recipient : players) {
                if (!ServerPlayNetworking.canSend(recipient, SYNC_ID)) {
                    continue;
                }
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeVarInt(players.size());
                for (int i = 0; i < counts.length; i++) {
                    buf.writeUuid(players.get(i).getUuid());
                    buf.writeVarInt(counts[i]);
                }
                ServerPlayNetworking.send(recipient, SYNC_ID, buf);
            }
        });
    }
}
