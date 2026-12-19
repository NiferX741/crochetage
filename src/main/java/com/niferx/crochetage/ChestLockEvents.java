package com.niferx.crochetage;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;

public final class ChestLockEvents {
    private ChestLockEvents() {}

    public static void register() {
        PlayerInteractEvent.RightClickBlock.BUS.addListener(ChestLockEvents::onBlock);
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(ChestLockEvents::onEntitySpecific);
        BlockEvent.BreakEvent.BUS.addListener(ChestLockEvents::onBreak);
        ChunkWatchEvent.Watch.BUS.addListener(ChestLockEvents::onWatch);
    }

    private static void onWatch(ChunkWatchEvent.Watch event) {
        ModNetwork.sendChunk(event.getPlayer(), event.getChunk());
    }

    private static boolean onBlock(PlayerInteractEvent.RightClickBlock event) {
        var locked = LockedContainers.findLocked(event.getLevel(), event.getPos());
        if (locked.isEmpty()) {
            return false;
        }
        denyUse(event);
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getLevel().isClientSide()) {
            return true;
        }
        Player player = event.getEntity();
        if (!LockedContainers.holdingLockpick(player)) {
            LockedContainers.tellLocked(player, event.getPos());
            return true;
        }
        LockedContainers.openMinigame(player, LockTarget.forBlock(event.getLevel(), event.getPos(), locked.get()));
        return true;
    }

    private static boolean onEntitySpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        return handleEntity(event, event.getTarget());
    }

    private static boolean handleEntity(PlayerInteractEvent event, Entity target) {
        if (!LockedContainers.isLockedEntity(target)) {
            return false;
        }
        event.setCancellationResult(InteractionResult.CONSUME);
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getLevel().isClientSide()) {
            return true;
        }
        Player player = event.getEntity();
        if (!LockedContainers.holdingLockpick(player)) {
            LockedContainers.tellLocked(player, target.blockPosition());
            return true;
        }
        if (target instanceof net.minecraft.world.RandomizableContainer container) {
            LockedContainers.openMinigame(player, LockTarget.forEntity(event.getLevel(), target, container));
        }
        return true;
    }

    private static boolean onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level)) {
            return false;
        }
        BlockPos pos = event.getPos();
        boolean locked = LockedContainers.findLocked(level, pos).isPresent();
        if (locked && !event.getPlayer().isCreative()) {
            event.setResult(Result.DENY);
            if (!level.isClientSide()) {
                LockedContainers.tellLocked(event.getPlayer(), pos);
            }
            return true;
        }
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && isContainer(level.getBlockState(pos))) {
            PickedChests.get(serverLevel).remove(pos);
            ModNetwork.sendOne(serverLevel, pos, (byte) 0);
        }
        return false;
    }

    private static boolean isContainer(BlockState state) {
        return state.getBlock() instanceof ChestBlock || state.getBlock() instanceof BarrelBlock;
    }

    private static void denyUse(PlayerInteractEvent.RightClickBlock event) {
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setUseBlock(Result.DENY);
        event.setUseItem(Result.DENY);
    }
}
