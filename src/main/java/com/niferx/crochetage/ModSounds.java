package com.niferx.crochetage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, CrochetageMod.MOD_ID);

    public static final RegistryObject<SoundEvent> UNLOCK = SOUNDS.register("unlock",
        () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(CrochetageMod.MOD_ID, "unlock"))
    );

    private ModSounds() {}
}
