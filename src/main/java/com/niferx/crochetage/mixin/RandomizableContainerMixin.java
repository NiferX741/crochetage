package com.niferx.crochetage.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.niferx.crochetage.LockDifficulty;
import com.niferx.crochetage.LockedContainers;

import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;

@Mixin(RandomizableContainer.class)
public interface RandomizableContainerMixin {
    @Inject(method = "unpackLootTable", at = @At("HEAD"), cancellable = true, remap = false)
    default void crochetage$keepLocked(Player player, CallbackInfo ci) {
        if (LockedContainers.unpackAllowed()) {
            return;
        }
        if (!(this instanceof RandomizableContainer container)) {
            return;
        }
        if (container.getLootTable() == null || LockDifficulty.isStarterChest(container.getLootTable())) {
            return;
        }
        if (!LockedContainers.isProtected(this)) {
            return;
        }
        ci.cancel();
    }
}
