package com.starmaylight.cabbtct.item;

import com.starmaylight.cabbtct.Cabbtct;
import com.starmaylight.cabbtct.block.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Cabbtct.MODID);

    public static final RegistryObject<Item> GRAVE = ITEMS.register("grave",
            () -> new BlockItem(ModBlocks.GRAVE.get(), new Item.Properties()));

    private ModItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
