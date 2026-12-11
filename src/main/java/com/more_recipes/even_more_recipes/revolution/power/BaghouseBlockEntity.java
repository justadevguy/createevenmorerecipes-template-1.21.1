package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Baghouse BE: collects Basic Slag and Sulfur (non-metal only) when mounted on/adjacent to a Smokestack or kiln.
 */
public class BaghouseBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final ItemStackHandler output = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };

    private boolean active;
    private boolean scanRequested = true;
    private int scanTimer;
    private int scrubTimer;

    public BaghouseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public void requestScan() {
        scanRequested = true;
    }

    public IItemHandler getItemHandler(Direction side) {
        return output;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        if (scanRequested || ++scanTimer >= 20) {
            scanTimer = 0;
            scanRequested = false;
            active = hasExhaustSource();
        }
        if (!active) {
            return;
        }
        if (++scrubTimer >= 200) {
            scrubTimer = 0;
            String id = level.random.nextInt(4) == 0 ? "createevenmorerecipes:sulfur" : "createevenmorerecipes:basic_slag";
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            if (item != Items.AIR) {
                ItemHandlerHelper.insertItemStacked(output, new ItemStack(item), false);
            }
        }
    }

    private boolean hasExhaustSource() {
        if (level == null) {
            return false;
        }
        for (Direction dir : Direction.values()) {
            String path = BuiltInRegistries.BLOCK.getKey(level.getBlockState(worldPosition.relative(dir)).getBlock()).getPath();
            if (path.contains("smokestack") || path.contains("rotary_kiln") || path.contains("blast_furnace")
                || path.contains("coke_oven")) {
                return true;
            }
        }
        return false;
    }

    public void extractToPlayer(Player player) {
        for (int i = 0; i < output.getSlots(); i++) {
            ItemStack extracted = output.extractItem(i, 64, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
                return;
            }
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Output", output.serializeNBT(registries));
        tag.putBoolean("Active", active);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Output")) output.deserializeNBT(registries, tag.getCompound("Output"));
        active = tag.getBoolean("Active");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("  Exhaust Scrubbing: " + (active ? "Active" : "No Smokestack/Kiln"))
            .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        return true;
    }
}
