package com.niferx.crochetage.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.niferx.crochetage.PadlockSync;

import net.minecraft.core.BlockPos;

public final class ClientPadlocks {
    private static final Map<BlockPos, Byte> STATES = new ConcurrentHashMap<>();

    private ClientPadlocks() {}

    public static void apply(PadlockSync message) {
        if (message.replaceChunk()) {
            STATES.entrySet().removeIf(entry -> {
                BlockPos pos = entry.getKey();
                return (pos.getX() >> 4) == message.chunkX() && (pos.getZ() >> 4) == message.chunkZ();
            });
        }
        for (int i = 0; i < message.positions().size(); i++) {
            BlockPos pos = message.positions().get(i);
            byte state = message.states()[i];
            if (state == 0) {
                STATES.remove(pos);
            } else {
                STATES.put(pos.immutable(), state);
            }
        }
    }

    public static void clear() {
        STATES.clear();
    }

    public static Map<BlockPos, Byte> states() {
        return STATES;
    }
}
