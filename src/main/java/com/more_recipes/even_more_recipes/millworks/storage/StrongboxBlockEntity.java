package com.more_recipes.even_more_recipes.millworks.storage;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** The Strongbox's 27 slots and owner. Not a vanilla Container itself, so hoppers only reach it through the capability. */
public class StrongboxBlockEntity extends BlockEntity implements MenuProvider {

    public static final int SLOTS = 27;

    private final SimpleContainer inv = new SimpleContainer(SLOTS) {
        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(StrongboxBlockEntity.this, player);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            StrongboxBlockEntity.this.setChanged();
        }
    };
    private final IItemHandler handler = MillStorage.wrap(inv);
    @Nullable
    private UUID owner;
    private boolean toggled;

    public StrongboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler handler() {
        return handler;
    }

    public boolean isUnlocked() {
        return toggled || getBlockState().getValue(StrongboxBlock.POWERED);
    }

    public boolean isOwner(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    public boolean canOpen(Player player) {
        return owner == null || isUnlocked() || isOwner(player) || player.isCreative();
    }

    public boolean toggleUnlocked() {
        toggled = !toggled;
        setChanged();
        return toggled;
    }

    void setOwnerIfNone(Player player) {
        if (owner == null) {
            owner = player.getUUID();
            setChanged();
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.createevenmorerecipes.strongbox");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return ChestMenu.threeRows(id, playerInventory, inv);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", inv.createTag(registries));
        if (owner != null)
            tag.putUUID("Owner", owner);
        tag.putBoolean("Unlocked", toggled);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inv.fromTag(tag.getList("Items", 10), registries);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        toggled = tag.getBoolean("Unlocked");
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(inv.getItems()));
        if (owner != null) {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Owner", owner);
            builder.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        ItemContainerContents contents = input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        for (int i = 0; i < SLOTS; i++)
            inv.setItem(i, ItemStack.EMPTY);
        net.minecraft.core.NonNullList<ItemStack> list = net.minecraft.core.NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        contents.copyInto(list);
        for (int i = 0; i < SLOTS; i++)
            inv.setItem(i, list.get(i));
        CustomData data = input.get(DataComponents.CUSTOM_DATA);
        if (data != null && data.contains("Owner"))
            owner = data.copyTag().getUUID("Owner");
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("Items");
        tag.remove("Owner");
        tag.remove("Unlocked");
    }
}
