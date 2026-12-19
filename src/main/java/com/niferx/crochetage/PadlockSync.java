package com.niferx.crochetage;

import java.util.ArrayList;
import java.util.List;

import com.niferx.crochetage.client.ClientPadlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraftforge.event.network.CustomPayloadEvent;

public record PadlockSync(boolean replaceChunk, int chunkX, int chunkZ, List<BlockPos> positions, byte[] states) {
    public static final byte CLOSED = 1;
    public static final byte OPEN = 2;

    public static void encode(PadlockSync message, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(message.replaceChunk);
        buf.writeVarInt(message.chunkX);
        buf.writeVarInt(message.chunkZ);
        buf.writeVarInt(message.positions.size());
        for (int i = 0; i < message.positions.size(); i++) {
            buf.writeBlockPos(message.positions.get(i));
            buf.writeByte(message.states[i]);
        }
    }

    public static PadlockSync decode(RegistryFriendlyByteBuf buf) {
        boolean replaceChunk = buf.readBoolean();
        int chunkX = buf.readVarInt();
        int chunkZ = buf.readVarInt();
        int count = buf.readVarInt();
        List<BlockPos> positions = new ArrayList<>(count);
        byte[] states = new byte[count];
        for (int i = 0; i < count; i++) {
            positions.add(buf.readBlockPos());
            states[i] = buf.readByte();
        }
        return new PadlockSync(replaceChunk, chunkX, chunkZ, positions, states);
    }

    public static void handle(PadlockSync message, CustomPayloadEvent.Context context) {
        context.enqueueWork(() -> ClientPadlocks.apply(message));
        context.setPacketHandled(true);
    }
}
