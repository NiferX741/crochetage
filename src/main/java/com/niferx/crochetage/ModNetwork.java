package com.niferx.crochetage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class ModNetwork {
    public static final SimpleChannel CHANNEL = ChannelBuilder.named("crochetage:main")
        .networkProtocolVersion(1)
        .simpleChannel();

    private ModNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(PadlockSync.class, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(PadlockSync::encode)
            .decoder(PadlockSync::decode)
            .consumerMainThread(PadlockSync::handle)
            .add();
        CHANNEL.build();
    }

    public static void sendChunk(ServerPlayer player, LevelChunk chunk) {
        if (!(chunk.getLevel() instanceof ServerLevel level)) {
            return;
        }
        List<BlockPos> positions = new ArrayList<>();
        List<Byte> states = new ArrayList<>();
        PickedChests picked = PickedChests.get(level);
        for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            byte state = stateOf(level, picked, blockEntity);
            if (state != 0) {
                positions.add(blockEntity.getBlockPos());
                states.add(state);
            }
        }
        send(player, new PadlockSync(true, chunk.getPos().x(), chunk.getPos().z(), positions, bytes(states)));
    }

    public static void sendOne(ServerLevel level, BlockPos pos, byte state) {
        LevelChunk chunk = level.getChunkAt(pos);
        PadlockSync message = new PadlockSync(false, chunk.getPos().x(), chunk.getPos().z(), List.of(pos.immutable()), new byte[] {state});
        CHANNEL.send(message, PacketDistributor.TRACKING_CHUNK.with(chunk));
    }

    private static void send(ServerPlayer player, PadlockSync message) {
        CHANNEL.send(message, PacketDistributor.PLAYER.with(player));
    }

    private static byte stateOf(ServerLevel level, PickedChests picked, BlockEntity blockEntity) {
        if (!LockedContainers.isProtected(blockEntity) || !(blockEntity instanceof net.minecraft.world.RandomizableContainer container)) {
            return 0;
        }
        BlockPos pos = blockEntity.getBlockPos();
        if (picked.contains(pos)) {
            return PadlockSync.OPEN;
        }
        if (LockedContainers.hasLockedLoot(container)) {
            return PadlockSync.CLOSED;
        }
        return 0;
    }

    private static byte[] bytes(List<Byte> states) {
        byte[] raw = new byte[states.size()];
        for (int i = 0; i < states.size(); i++) {
            raw[i] = states.get(i);
        }
        return raw;
    }
}
