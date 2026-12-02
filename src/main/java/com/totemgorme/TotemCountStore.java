package com.totemgorme;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;

public final class TotemCountStore {
    private static Map<UUID, Integer> counts = new HashMap<>();

    private TotemCountStore() {}

    public static void replaceAll(Map<UUID, Integer> newCounts) {
        counts = newCounts;
    }

    public static void clear() {
        counts = new HashMap<>();
    }

    public static OptionalInt get(UUID playerId) {
        Integer value = counts.get(playerId);
        return value == null ? OptionalInt.empty() : OptionalInt.of(value);
    }
}
