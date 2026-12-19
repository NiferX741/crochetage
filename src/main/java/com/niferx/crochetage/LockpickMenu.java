package com.niferx.crochetage;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class LockpickMenu extends AbstractContainerMenu {
    private static final int PINS = 0;
    private static final int MISSES = 1;
    private static final int SUCCESS_DAMAGE = 1;

    private final LockTarget target;
    private final SimpleContainerData progress = new SimpleContainerData(2);
    private long lastAttempt = Long.MIN_VALUE;
    private boolean closing;

    public LockpickMenu(int containerId, Inventory inventory, LockTarget target) {
        super(ModMenus.LOCKPICK.get(), containerId);
        this.target = target;
        this.addDataSlots(this.progress);
    }

    public static LockpickMenu fromNetwork(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        return new LockpickMenu(containerId, inventory, LockTarget.read(buf));
    }

    public LockTarget target() {
        return this.target;
    }

    public int pinsDone() {
        return this.progress.get(PINS);
    }

    public int misses() {
        return this.progress.get(MISSES);
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.closing) {
            return true;
        }
        if (this.target.entity()) {
            Entity entity = player.level().getEntity(this.target.entityId());
            return entity != null && entity.isAlive() && player.distanceToSqr(entity) <= 64.0;
        }
        return player.distanceToSqr(this.target.pos().getX() + 0.5, this.target.pos().getY() + 0.5, this.target.pos().getZ() + 0.5) <= 64.0
            && LockedContainers.findLocked(player.level(), this.target.pos()).isPresent();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, ContainerInput containerInput, Player player) {
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < 1 || buttonId > 1001 || this.closing || !(player instanceof ServerPlayer)) {
            return false;
        }
        if (!this.stillValid(player) || !LockedContainers.holdingLockpick(player)) {
            this.fail(player);
            return true;
        }
        long now = player.level().getGameTime();
        if (this.lastAttempt >= 0 && now - this.lastAttempt < 4) {
            return true;
        }
        this.lastAttempt = now;
        if (this.hitsZone(now, buttonId)) {
            this.pin(player);
        } else {
            this.miss(player);
        }
        return true;
    }

    private boolean hitsZone(long now, int buttonId) {
        LockDifficulty difficulty = this.target.difficulty();
        float center = LockMath.zoneCenter(this.target.seed(), this.pinsDone());
        double claimed = LockMath.decodeNeedle(buttonId);
        if (!Double.isNaN(claimed)) {
            return this.needleWasVisible(now, claimed) && LockMath.inZone(claimed, center, difficulty.zone());
        }
        int grace = this.target.difficulty().grace();
        for (int back = 0; back <= grace; back++) {
            double needle = LockMath.needle(now - back, 0.0f, this.target.startTime(), difficulty.period());
            if (LockMath.inZone(needle, center, difficulty.zone())) {
                return true;
            }
        }
        return false;
    }

    private boolean needleWasVisible(long now, double claimed) {
        double min = 1.0;
        double max = 0.0;
        int period = this.target.difficulty().period();
        int grace = this.target.difficulty().grace();
        for (int back = 0; back <= grace; back++) {
            for (int step = 0; step <= 2; step++) {
                double needle = LockMath.needle(now - back, step * 0.5f, this.target.startTime(), period);
                min = Math.min(min, needle);
                max = Math.max(max, needle);
            }
        }
        return claimed >= min - 0.03 && claimed <= max + 0.03;
    }

    private void pin(Player player) {
        int done = this.pinsDone() + 1;
        this.progress.set(PINS, done);
        if (done >= this.target.difficulty().pins()) {
            this.openChest(player);
            return;
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45f, 1.15f + done * 0.08f);
    }

    private void miss(Player player) {
        this.progress.set(MISSES, this.misses() + 1);
        LockDifficulty difficulty = this.target.difficulty();
        LockedContainers.damageLockpick(player, difficulty.missDamage());
        player.level().playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.45f, 0.7f);
        if (this.misses() >= difficulty.maxMisses() || !LockedContainers.holdingLockpick(player)) {
            this.fail(player);
        }
    }

    private void openChest(Player player) {
        if (this.closing || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        this.closing = true;
        LockedContainers.damageLockpick(player, SUCCESS_DAMAGE);
        player.level().playSound(null, this.target.pos(), ModSounds.UNLOCK.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
        player.sendOverlayMessage(Component.translatable("crochetage.success"));
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().execute(() -> {
                if (serverPlayer.containerMenu == this) {
                    LockedContainers.openVanilla(serverPlayer, this.target);
                }
            });
        }
    }

    private void fail(Player player) {
        if (this.closing) {
            return;
        }
        this.closing = true;
        player.sendOverlayMessage(Component.translatable("crochetage.fail"));
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.getServer().execute(() -> {
                if (player.containerMenu == this) {
                    player.closeContainer();
                }
            });
        }
    }
}
