package com.more_recipes.even_more_recipes.thermal.controller;

import java.util.List;

import com.more_recipes.even_more_recipes.mixin.BlazeBurnerBlockEntityInvoker;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlockEntity;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.api.registry.CreateDataMaps;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Feeds the Blaze Burner it faces, but only when the basin above that burner holds a recipe that needs more heat
 * than the burner gives ({@link HeatDemand}). Slot 0 takes regular fuel, slot 1 special fuel (Blaze Cakes); an
 * item is sorted into its slot as Create's burner classifies it. A Heated demand only ever burns regular fuel,
 * a Superheated demand only special fuel. Stops while redstone-powered.
 */
public class BurnerControllerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_INTERVAL = 10;
    public static final int REGULAR_SLOT = 0;
    public static final int SPECIAL_SLOT = 1;

    /** How Create's burner would treat an item, as far as the controller's slots are concerned. */
    public enum FuelClass { NONE, REGULAR, SPECIAL }

    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            FuelClass fuel = classify(stack);
            return slot == REGULAR_SLOT ? fuel == FuelClass.REGULAR : fuel == FuelClass.SPECIAL;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                notifyUpdate();
        }
    };

    private HeatCondition demand = HeatCondition.NONE;

    public BurnerControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<BurnerControllerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public ItemStackHandler inventory() {
        return inventory;
    }

    public HeatCondition demand() {
        return demand;
    }

    /** Mirrors Create's {@code BlazeBurnerBlockEntity.tryUpdateFuel}: special fuel first, then regular. */
    @SuppressWarnings("removal") // Create keeps the fuel tags as a fallback for data maps
    public static FuelClass classify(ItemStack stack) {
        if (stack.isEmpty())
            return FuelClass.NONE;
        Holder<Item> holder = stack.getItem().builtInRegistryHolder();
        if (holder.getData(CreateDataMaps.SUPERHEATED_BLAZE_BURNER_FUELS) != null
            || AllItemTags.BLAZE_BURNER_FUEL_SPECIAL.matches(stack))
            return FuelClass.SPECIAL;
        if (holder.getData(CreateDataMaps.REGULAR_BLAZE_BURNER_FUELS) != null || stack.getBurnTime(null) > 0
            || AllItemTags.BLAZE_BURNER_FUEL_REGULAR.matches(stack))
            return FuelClass.REGULAR;
        return FuelClass.NONE;
    }

    public Direction facing() {
        return getBlockState().getValue(BurnerControllerBlock.FACING);
    }

    public boolean isLocked() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_INTERVAL != 0)
            return;
        if (isLocked())
            return;

        BlockPos burnerPos = worldPosition.relative(facing());
        if (!(level.getBlockEntity(burnerPos) instanceof BlazeBurnerBlockEntity burner) || burner.isCreative()) {
            setDemand(HeatCondition.NONE);
            return;
        }
        HeatCondition required = HeatDemand.required(level, burnerPos);
        setDemand(required);
        if (required == HeatCondition.NONE)
            return;

        HeatLevel heat = burner.getHeatLevelFromBlock();
        FuelType fuel = burner.getActiveFuel();
        boolean running = burner.getRemainingBurnTime() >= BlazeBurnerBlockEntity.INSERTION_THRESHOLD;
        boolean needsFuel;
        int slot;
        if (burner instanceof ExtremeBlazeBurnerBlockEntity) {
            // An Extreme burner is Heated with no fuel and Superheated on any regular fuel (a cake makes it Ultra),
            // so Heated needs nothing and Superheated takes regular fuel, never a cake.
            if (required == HeatCondition.HEATED)
                return;
            slot = REGULAR_SLOT;
            needsFuel = heat != HeatLevel.SEETHING || (fuel == FuelType.NORMAL && !running);
        } else if (required == HeatCondition.HEATED) {
            slot = REGULAR_SLOT;
            needsFuel = !HeatCondition.HEATED.testBlazeBurner(heat) || (fuel == FuelType.NORMAL && !running);
        } else {
            slot = SPECIAL_SLOT;
            needsFuel = heat != HeatLevel.SEETHING || (fuel == FuelType.SPECIAL && !running);
        }
        if (!needsFuel)
            return;

        ItemStack stack = inventory.getStackInSlot(slot);
        if (stack.isEmpty())
            return;
        ItemStack one = stack.copyWithCount(1);
        BlazeBurnerBlockEntityInvoker invoker = (BlazeBurnerBlockEntityInvoker) burner;
        if (!invoker.createevenmorerecipes$tryUpdateFuel(one, false, true)
            || !invoker.createevenmorerecipes$tryUpdateFuel(one, false, false))
            return;

        ItemStack taken = inventory.extractItem(slot, 1, false);
        ItemStack remainder = taken.getCraftingRemainingItem();
        if (!remainder.isEmpty())
            Block.popResource(level, worldPosition, remainder);
    }

    private void setDemand(HeatCondition newDemand) {
        if (demand == newDemand)
            return;
        demand = newDemand;
        notifyUpdate();
    }

    /** Called when the block is broken. */
    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inventory);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Inventory", inventory.serializeNBT(registries));
        compound.putInt("Demand", demand.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        demand = HeatCondition.values()[Math.min(compound.getInt("Demand"), HeatCondition.values().length - 1)];
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.burner_controller")));
        if (isLocked())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.burner_controller.locked")
                .withStyle(ChatFormatting.RED)));

        Component demandText = Component.translatable("createevenmorerecipes.burner_controller.demand." + demand.getSerializedName())
            .withStyle(style -> style.withColor(demand == HeatCondition.NONE ? 0xAAAAAA : demand.getColor()));
        tooltip.add(line("demand", demandText));

        BlockState burnerState = level == null ? null : level.getBlockState(worldPosition.relative(facing()));
        Component burnerText = burnerState != null && burnerState.hasProperty(BlazeBurnerBlock.HEAT_LEVEL)
            ? Component.translatable("createevenmorerecipes.burner_controller.heat."
                + burnerState.getValue(BlazeBurnerBlock.HEAT_LEVEL).getSerializedName()).withStyle(ChatFormatting.WHITE)
            : Component.translatable("createevenmorerecipes.burner_controller.no_burner").withStyle(ChatFormatting.RED);
        tooltip.add(line("burner", burnerText));

        tooltip.add(line("regular", Component.literal(String.valueOf(inventory.getStackInSlot(REGULAR_SLOT).getCount()))
            .withStyle(ChatFormatting.GOLD)));
        tooltip.add(line("special", Component.literal(String.valueOf(inventory.getStackInSlot(SPECIAL_SLOT).getCount()))
            .withStyle(ChatFormatting.GOLD)));
        return true;
    }

    private static Component line(String key, Component value) {
        return Component.literal("    ")
            .append(Component.translatable("createevenmorerecipes.burner_controller." + key).withStyle(ChatFormatting.GRAY))
            .append(Component.literal(" ")).append(value);
    }
}
