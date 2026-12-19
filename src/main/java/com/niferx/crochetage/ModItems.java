package com.niferx.crochetage;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CrochetageMod.MOD_ID);

    public static final RegistryObject<Item> LOCKPICK = ITEMS.register("lockpick",
        () -> new Item(new Item.Properties()
            .setId(ITEMS.key("lockpick"))
            .durability(64))
    );

    private ModItems() {}

    public static void registerCreativeTab() {
        BuildCreativeModeTabContentsEvent.BUS.addListener(ModItems::addToTools);
    }

    private static void addToTools(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(LOCKPICK);
        }
    }
}
