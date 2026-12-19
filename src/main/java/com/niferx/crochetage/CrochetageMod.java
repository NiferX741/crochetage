package com.niferx.crochetage;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CrochetageMod.MOD_ID)
public final class CrochetageMod {
    public static final String MOD_ID = "crochetage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CrochetageMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ModItems.ITEMS.register(modBusGroup);
        ModMenus.MENUS.register(modBusGroup);
        ModSounds.SOUNDS.register(modBusGroup);
        ModItems.registerCreativeTab();
        ModNetwork.register();
        ChestLockEvents.register();
        LOGGER.info("Crochetage chargé : les coffres de génération se crochètent");
    }
}
