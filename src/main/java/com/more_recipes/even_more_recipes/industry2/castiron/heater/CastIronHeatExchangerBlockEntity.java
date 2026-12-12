package com.more_recipes.even_more_recipes.industry2.castiron.heater;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Burns solid fuel from a {@value #SLOTS}-slot buffer, only while the Basin or machine above demands heat
 * ({@link HeatDemander}, {@link HeatDemand}). Coal and charcoal burn {@value #COAL_TIME} work ticks, coke
 * {@value #COKE_TIME}, a coal block {@value #BLOCK_TIME}. It gives Heated (KINDLED) only: a Superheated demand is blocked.
 */
public class CastIronHeatExchangerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int SLOTS = 4;
    public static final int COAL_TIME = 1600;
    public static final int COKE_TIME = 3200;
    public static final int BLOCK_TIME = 14400;
    public static final int CHECK_INTERVAL = 20;

    public static final TagKey<Item> COKE =
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "coke"));

    /** What the heater is doing, for the goggle text. */
    public enum Work { IDLE, WORKING, BLOCKED }

    public final ItemStackHandler fuelInv = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isFuel(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IItemHandler insertOnly = new InsertOnly();

    private int burnLeft;
    private int burnTotal;
    private int checkCooldown;
    private Work work = Work.IDLE;

    public CastIronHeatExchangerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public static boolean isFuel(ItemStack stack) {
        return burnTime(stack) > 0;
    }

    /** Work ticks one item burns; 0 if it is no fuel. */
    public static int burnTime(ItemStack stack) {
        if (stack.is(Items.COAL_BLOCK))
            return BLOCK_TIME;
        if (stack.is(COKE))
            return COKE_TIME;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL))
            return COAL_TIME;
        return 0;
    }

    public IItemHandler itemHandler() {
        return insertOnly;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            setWork(findWork());
        }
        if (work == Work.WORKING) {
            if (burnLeft <= 0)
                lightNext();
            if (burnLeft > 0)
                burnLeft--;
        }
        setHeat(burnLeft > 0 ? HeatLevel.KINDLED : HeatLevel.NONE);
    }

    private void lightNext() {
        for (int slot = 0; slot < fuelInv.getSlots(); slot++) {
            ItemStack stack = fuelInv.getStackInSlot(slot);
            int time = burnTime(stack);
            if (time > 0) {
                fuelInv.extractItem(slot, 1, false);
                burnLeft = burnTotal = time;
                setChanged();
                return;
            }
        }
    }

    private Work findWork() {
        HeatCondition demand;
        BlockEntity above = level.getBlockEntity(worldPosition.above());
        if (above instanceof HeatDemander machine)
            demand = machine.heatDemand();
        else
            demand = HeatDemand.required(level, worldPosition);
        if (demand == HeatCondition.NONE)
            return Work.IDLE;
        return demand == HeatCondition.HEATED ? Work.WORKING : Work.BLOCKED;
    }

    private void setWork(Work newWork) {
        if (work == newWork)
            return;
        work = newWork;
        notifyUpdate();
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof CastIronHeatExchangerBlock) || state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuelInv);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("BurnLeft", burnLeft);
        compound.putInt("BurnTotal", burnTotal);
        compound.put("Fuel", fuelInv.serializeNBT(registries));
        if (clientPacket)
            compound.putInt("Work", work.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        burnLeft = compound.getInt("BurnLeft");
        burnTotal = compound.getInt("BurnTotal");
        fuelInv.deserializeNBT(registries, compound.getCompound("Fuel"));
        if (clientPacket)
            work = Work.values()[Math.min(compound.getInt("Work"), Work.values().length - 1)];
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        int items = 0;
        for (int slot = 0; slot < fuelInv.getSlots(); slot++)
            items += fuelInv.getStackInSlot(slot).getCount();
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.cast_iron_heat_exchanger.fuel", items))
            .withStyle(items == 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.cast_iron_heat_exchanger.burn",
            burnLeft / 20)).withStyle(burnLeft > 0 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        if (work == Work.BLOCKED)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.cast_iron_heat_exchanger.blocked"))
                .withStyle(ChatFormatting.YELLOW));
        return true;
    }

    /** The buffer: fuel in, nothing out. */
    private class InsertOnly implements IItemHandler {
        @Override
        public int getSlots() {
            return fuelInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return fuelInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return fuelInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return fuelInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return fuelInv.isItemValid(slot, stack);
        }
    }
}
