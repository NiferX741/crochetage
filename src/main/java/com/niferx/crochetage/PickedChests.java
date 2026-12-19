package com.niferx.crochetage;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class PickedChests extends SavedData {
    public static final Codec<PickedChests> CODEC = BlockPos.CODEC.listOf().xmap(PickedChests::fromList, PickedChests::toList);
    public static final SavedDataType<PickedChests> TYPE = new SavedDataType<>(
        Identifier.parse("crochetage:picked_chests"),
        PickedChests::new,
        CODEC,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE
    );

    private final Set<BlockPos> positions = new HashSet<>();

    public PickedChests() {}

    public static PickedChests get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean contains(BlockPos pos) {
        return this.positions.contains(pos);
    }

    public void add(BlockPos pos) {
        if (this.positions.add(pos.immutable())) {
            this.setDirty();
        }
    }

    public boolean remove(BlockPos pos) {
        if (this.positions.remove(pos)) {
            this.setDirty();
            return true;
        }
        return false;
    }

    private static PickedChests fromList(List<BlockPos> positions) {
        PickedChests data = new PickedChests();
        for (BlockPos pos : positions) {
            data.positions.add(pos.immutable());
        }
        return data;
    }

    private List<BlockPos> toList() {
        return new ArrayList<>(this.positions);
    }
}
