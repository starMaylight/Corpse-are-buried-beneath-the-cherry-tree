package com.starmaylight.cabbtct;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = Cabbtct.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.IntValue SEARCH_RADIUS = BUILDER
            .comment("Horizontal radius (chebyshev) to scan around the death position for suitable ground.")
            .defineInRange("searchRadius", 2, 0, 8);

    private static final ForgeConfigSpec.IntValue SEARCH_DEPTH = BUILDER
            .comment("Maximum number of blocks to scan downward from the death position when looking for ground.")
            .defineInRange("searchDepth", 16, 1, 64);

    private static final ForgeConfigSpec.BooleanValue ANNOUNCE_LOCATION = BUILDER
            .comment("If true, send a chat message to the dying player telling them where their grave was placed.")
            .define("announceLocation", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static int searchRadius;
    public static int searchDepth;
    public static boolean announceLocation;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        searchRadius     = SEARCH_RADIUS.get();
        searchDepth      = SEARCH_DEPTH.get();
        announceLocation = ANNOUNCE_LOCATION.get();
    }
}
