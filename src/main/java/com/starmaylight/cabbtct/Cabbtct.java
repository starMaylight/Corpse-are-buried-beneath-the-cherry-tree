package com.starmaylight.cabbtct;

import com.mojang.logging.LogUtils;
import com.starmaylight.cabbtct.block.ModBlocks;
import com.starmaylight.cabbtct.block.entity.ModBlockEntities;
import com.starmaylight.cabbtct.item.ModCreativeTabs;
import com.starmaylight.cabbtct.item.ModItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Cabbtct.MODID)
public class Cabbtct {

    public static final String MODID = "cabbtct";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Cabbtct() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modBus);
        ModBlockEntities.register(modBus);
        ModItems.register(modBus);
        ModCreativeTabs.register(modBus);

        MinecraftForge.EVENT_BUS.register(this);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        LOGGER.info("cabbtct initialized");
    }
}
