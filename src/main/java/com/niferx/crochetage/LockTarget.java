package com.niferx.crochetage;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.RandomizableContainer;

public record LockTarget(
    boolean entity,
    BlockPos pos,
    int entityId,
    LockDifficulty difficulty,
    long seed,
    long startTime
) {
    public static LockTarget forBlock(Level level, BlockPos clicked, RandomizableContainer container) {
        return new LockTarget(
            false,
            clicked,
            -1,
            LockDifficulty.of(container.getLootTable()),
            level.getRandom().nextLong(),
            level.getGameTime()
        );
    }

    public static LockTarget forEntity(Level level, net.minecraft.world.entity.Entity entity, RandomizableContainer container) {
        return new LockTarget(
            true,
            entity.blockPosition(),
            entity.getId(),
            LockDifficulty.of(container.getLootTable()),
            level.getRandom().nextLong(),
            level.getGameTime()
        );
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.entity);
        buf.writeBlockPos(this.pos);
        buf.writeVarInt(this.entityId);
        buf.writeByte(this.difficulty.ordinal());
        buf.writeLong(this.seed);
        buf.writeLong(this.startTime);
    }

    public static LockTarget read(FriendlyByteBuf buf) {
        boolean entity = buf.readBoolean();
        BlockPos pos = buf.readBlockPos();
        int entityId = buf.readVarInt();
        LockDifficulty[] values = LockDifficulty.values();
        LockDifficulty difficulty = values[Math.floorMod(buf.readByte(), values.length)];
        return new LockTarget(entity, pos, entityId, difficulty, buf.readLong(), buf.readLong());
    }
}
