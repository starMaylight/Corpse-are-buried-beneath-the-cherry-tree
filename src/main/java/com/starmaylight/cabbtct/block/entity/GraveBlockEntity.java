package com.starmaylight.cabbtct.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class GraveBlockEntity extends BlockEntity {

    private final NonNullList<ItemStack> items = NonNullList.create();
    private @Nullable UUID ownerUUID;
    private String ownerName = "";
    private @Nullable BlockPos originalPos;
    private long deathTime;

    public GraveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRAVE.get(), pos, state);
    }

    public void setOwner(UUID uuid, String name) {
        this.ownerUUID = uuid;
        this.ownerName = name == null ? "" : name;
        setChanged();
    }

    public void setOriginalPos(BlockPos pos) {
        this.originalPos = pos.immutable();
        setChanged();
    }

    public void setItems(List<ItemStack> stacks) {
        this.items.clear();
        for (ItemStack s : stacks) {
            if (s != null && !s.isEmpty()) {
                this.items.add(s.copy());
            }
        }
        setChanged();
    }

    public void setDeathTime(long t) {
        this.deathTime = t;
    }

    public @Nullable UUID getOwnerUUID() {
        return ownerUUID;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public @Nullable BlockPos getOriginalPos() {
        return originalPos;
    }

    public boolean isAtOriginalPosition() {
        return originalPos != null && originalPos.equals(worldPosition);
    }

    public boolean canBeBrokenBy(Player player) {
        if (player.getAbilities().instabuild) return true;
        if (player.hasPermissions(2)) return true;
        return ownerUUID != null && ownerUUID.equals(player.getUUID());
    }

    public void dropContents(Level level, BlockPos pos) {
        for (ItemStack s : items) {
            if (!s.isEmpty()) {
                Containers.dropItemStack(level,
                        pos.getX() + 0.5D,
                        pos.getY() + 0.5D,
                        pos.getZ() + 0.5D,
                        s);
            }
        }
        items.clear();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (ownerUUID != null) tag.putUUID("OwnerUUID", ownerUUID);
        tag.putString("OwnerName", ownerName);
        if (originalPos != null) tag.put("OriginalPos", NbtUtils.writeBlockPos(originalPos));
        tag.putLong("DeathTime", deathTime);
        ListTag list = new ListTag();
        for (ItemStack s : items) {
            if (!s.isEmpty()) {
                CompoundTag t = new CompoundTag();
                s.save(t);
                list.add(t);
            }
        }
        tag.put("Items", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ownerUUID = tag.hasUUID("OwnerUUID") ? tag.getUUID("OwnerUUID") : null;
        ownerName = tag.getString("OwnerName");
        originalPos = tag.contains("OriginalPos", Tag.TAG_COMPOUND)
                ? NbtUtils.readBlockPos(tag.getCompound("OriginalPos"))
                : null;
        deathTime = tag.getLong("DeathTime");
        items.clear();
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack s = ItemStack.of(list.getCompound(i));
            if (!s.isEmpty()) items.add(s);
        }
    }
}
