package com.niferx.crochetage;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CrochetageMod.MOD_ID);

    public static final RegistryObject<MenuType<LockpickMenu>> LOCKPICK = MENUS.register("lockpick",
        () -> IForgeMenuType.create(LockpickMenu::fromNetwork)
    );

    private ModMenus() {}
}
