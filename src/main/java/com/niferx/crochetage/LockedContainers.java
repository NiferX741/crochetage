package com.niferx.crochetage;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class LockedContainers {
    private static final ThreadLocal<Boolean> ALLOW_UNPACK = ThreadLocal.withInitial(() -> false);

    private LockedContainers() {}

    public static boolean unpackAllowed() {
        return Boolean.TRUE.equals(ALLOW_UNPACK.get());
    }

    public static void allow(Runnable action) {
        ALLOW_UNPACK.set(true);
        try {
            action.run();
        } finally {
            ALLOW_UNPACK.set(false);
        }
    }

    public static Optional<RandomizableContainer> findLocked(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock) && !(state.getBlock() instanceof BarrelBlock)) {
            return Optional.empty();
        }
        RandomizableContainer direct = asLocked(level.getBlockEntity(pos));
        if (direct != null) {
            return Optional.of(direct);
        }
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos other = pos.relative(ChestBlock.getConnectedDirection(state));
            RandomizableContainer linked = asLocked(level.getBlockEntity(other));
            if (linked != null) {
                return Optional.of(linked);
            }
        }
        return Optional.empty();
    }

    public static boolean isLockedEntity(Entity entity) {
        if (!isLootVehicle(entity) || !(entity instanceof RandomizableContainer container)) {
            return false;
        }
        return isLockedTable(container);
    }

    public static boolean isProtected(Object self) {
        if (self instanceof BlockEntity blockEntity) {
            BlockState state = blockEntity.getBlockState();
            return state.getBlock() instanceof ChestBlock || state.getBlock() instanceof BarrelBlock;
        }
        return self instanceof Entity entity && isLootVehicle(entity);
    }

    @Nullable
    public static InteractionHand lockpickHand(Player player) {
        if (player.getMainHandItem().is(ModItems.LOCKPICK.get())) {
            return InteractionHand.MAIN_HAND;
        }
        if (player.getOffhandItem().is(ModItems.LOCKPICK.get())) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    public static boolean hasLockedLoot(RandomizableContainer container) {
        return isLockedTable(container);
    }

    public static void markPicked(Level level, BlockPos clicked) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos owner = clicked;
        Optional<RandomizableContainer> locked = findLocked(level, clicked);
        if (locked.isPresent() && locked.get() instanceof BlockEntity blockEntity) {
            owner = blockEntity.getBlockPos();
        }
        PickedChests.get(serverLevel).add(owner);
        ModNetwork.sendOne(serverLevel, owner, PadlockSync.OPEN);
    }

    public static boolean holdingLockpick(Player player) {
        return lockpickHand(player) != null;
    }

    public static void tellLocked(Player player, BlockPos pos) {
        player.sendOverlayMessage(Component.translatable("crochetage.need_pick"));
        player.level().playSound(null, pos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.55f, 0.45f);
    }

    public static void openMinigame(Player player, LockTarget target) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (serverPlayer.containerMenu instanceof LockpickMenu) {
            return;
        }
        serverPlayer.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
        serverPlayer.openMenu(new SimpleMenuProvider(
            (id, inventory, opener) -> new LockpickMenu(id, inventory, target),
            Component.translatable("crochetage.lock.title")
        ), target::write);
    }

    public static void openVanilla(ServerPlayer player, LockTarget target) {
        allow(() -> {
            Level level = player.level();
            if (target.entity()) {
                Entity entity = level.getEntity(target.entityId());
                if (entity instanceof MenuProvider provider) {
                    player.openMenu(provider);
                }
                return;
            }
            BlockState state = level.getBlockState(target.pos());
            MenuProvider provider = state.getMenuProvider(level, target.pos());
            if (provider != null) {
                markPicked(level, target.pos());
                player.openMenu(provider);
            }
        });
    }

    public static void damageLockpick(Player player, int amount) {
        InteractionHand hand = lockpickHand(player);
        if (hand == null) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        stack.hurtAndBreak(amount, player, hand.asEquipmentSlot());
    }

    @Nullable
    private static RandomizableContainer asLocked(@Nullable BlockEntity blockEntity) {
        if (blockEntity instanceof RandomizableContainer container && isLockedTable(container)) {
            return container;
        }
        return null;
    }

    private static boolean isLockedTable(RandomizableContainer container) {
        var table = container.getLootTable();
        return table != null && !LockDifficulty.isStarterChest(table);
    }

    private static boolean isLootVehicle(Entity entity) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (id == null) {
            return false;
        }
        String path = id.getPath();
        return path.equals("chest_minecart") || path.equals("chest_boat") || path.equals("bamboo_chest_raft");
    }
}
