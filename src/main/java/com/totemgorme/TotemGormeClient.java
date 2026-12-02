package com.totemgorme;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TotemGormeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(TotemGorme.SYNC_ID, (client, handler, buf, responseSender) -> {
            Map<UUID, Integer> parsed = new HashMap<>();
            try {
                int entries = buf.readVarInt();
                if (entries < 0 || entries > TotemGorme.MAX_ENTRIES) {
                    return;
                }
                for (int i = 0; i < entries; i++) {
                    UUID id = buf.readUuid();
                    int count = buf.readVarInt();
                    parsed.put(id, count);
                }
            } catch (RuntimeException malformed) {
                return;
            }
            client.execute(() -> TotemCountStore.replaceAll(parsed));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TotemCountStore.clear());
    }
}
