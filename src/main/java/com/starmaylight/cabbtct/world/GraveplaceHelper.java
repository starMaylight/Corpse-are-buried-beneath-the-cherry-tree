package com.starmaylight.cabbtct.world;

import com.starmaylight.cabbtct.Config;
import com.starmaylight.cabbtct.block.GraveBlock;
import com.starmaylight.cabbtct.block.ModBlocks;
import com.starmaylight.cabbtct.block.entity.GraveBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public final class GraveplaceHelper {

    private GraveplaceHelper() {}

    public static boolean placeGraveAndCherry(ServerLevel level,
                                              BlockPos deathPos,
                                              ServerPlayer player,
                                              List<ItemStack> drops) {
        int radius = Math.max(0, Config.searchRadius);
        int depth  = Math.max(1, Config.searchDepth);

        BlockPos candidate = findGroundCandidate(level, deathPos.above(), radius, depth);
        BlockPos gravePos;

        if (candidate == null) {
            gravePos = deathPos;
        } else {
            boolean treePlaced = tryPlaceCherry(level, candidate);
            gravePos = treePlaced ? candidate.below() : candidate;
        }

        BlockState graveState = ModBlocks.GRAVE.get().defaultBlockState()
                .setValue(GraveBlock.FACING, player.getDirection().getOpposite());

        if (!level.setBlock(gravePos, graveState, Block.UPDATE_ALL)) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(gravePos);
        if (!(be instanceof GraveBlockEntity grave)) {
            return false;
        }
        grave.setOwner(player.getUUID(), player.getGameProfile().getName());
        grave.setOriginalPos(gravePos);
        grave.setItems(drops);
        grave.setDeathTime(level.getGameTime());
        grave.setChanged();

        if (Config.announceLocation) {
            player.sendSystemMessage(Component.translatable(
                    "message.cabbtct.grave_placed",
                    gravePos.getX(), gravePos.getY(), gravePos.getZ()));
        }
        return true;
    }

    @Nullable
    private static BlockPos findGroundCandidate(ServerLevel level, BlockPos start, int radius, int depth) {
        BlockPos.MutableBlockPos cur = new BlockPos.MutableBlockPos();
        int minY = level.getMinBuildHeight() + 1;
        for (int r = 0; r <= radius; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (r > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int baseY = start.getY();
                    for (int dy = 0; dy < depth; dy++) {
                        int y = baseY - dy;
                        if (y < minY) break;
                        cur.set(start.getX() + dx, y, start.getZ() + dz);
                        BlockState here = level.getBlockState(cur);
                        if (!here.canBeReplaced()) continue;
                        BlockPos belowPos = cur.below();
                        BlockState below = level.getBlockState(belowPos);
                        if (below.isFaceSturdy(level, belowPos, Direction.UP)) {
                            return cur.immutable();
                        }
                    }
                }
            }
        }
        return null;
    }

    private static boolean tryPlaceCherry(ServerLevel level, BlockPos basePos) {
        Registry<ConfiguredFeature<?, ?>> registry = level.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE);
        Optional<Holder.Reference<ConfiguredFeature<?, ?>>> holderOpt = registry.getHolder(TreeFeatures.CHERRY);
        if (holderOpt.isEmpty()) return false;
        ConfiguredFeature<?, ?> feature = holderOpt.get().value();

        BlockPos soilPos = basePos.below();
        BlockState originalSoil = level.getBlockState(soilPos);
        boolean replacedSoil = false;
        if (!originalSoil.is(BlockTags.DIRT)) {
            level.setBlock(soilPos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
            replacedSoil = true;
        }

        boolean placed;
        try {
            placed = feature.place(level, level.getChunkSource().getGenerator(), level.random, basePos);
        } catch (Exception ignored) {
            placed = false;
        }

        if (!placed && replacedSoil) {
            level.setBlock(soilPos, originalSoil, Block.UPDATE_ALL);
        }
        return placed;
    }
}
