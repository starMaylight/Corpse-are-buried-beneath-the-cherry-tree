package com.starmaylight.cabbtct.event;

import com.starmaylight.cabbtct.Cabbtct;
import com.starmaylight.cabbtct.block.ModBlocks;
import com.starmaylight.cabbtct.block.entity.GraveBlockEntity;
import com.starmaylight.cabbtct.world.GraveplaceHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mod.EventBusSubscriber(modid = Cabbtct.MODID)
public class ModEvents {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.level().isClientSide) return;
        Collection<ItemEntity> drops = event.getDrops();
        if (drops.isEmpty()) return;

        List<ItemStack> stacks = new ArrayList<>(drops.size());
        for (ItemEntity ie : drops) {
            ItemStack s = ie.getItem();
            if (s != null && !s.isEmpty()) stacks.add(s.copy());
        }
        if (stacks.isEmpty()) return;

        boolean placed = GraveplaceHelper.placeGraveAndCherry(
                (ServerLevel) player.level(),
                player.blockPosition(),
                player,
                stacks);
        if (placed) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.getState().is(ModBlocks.GRAVE.get())) return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
        if (!(be instanceof GraveBlockEntity grave)) return;
        Player player = event.getPlayer();
        if (!grave.canBeBrokenBy(player)) {
            event.setCanceled(true);
            player.displayClientMessage(
                    Component.translatable("message.cabbtct.no_permission"), true);
        }
    }
}
