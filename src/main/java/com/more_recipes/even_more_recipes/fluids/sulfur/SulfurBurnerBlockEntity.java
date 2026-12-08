package com.more_recipes.even_more_recipes.fluids.sulfur;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Sulfur Burner (F4a C4). Burns while it has sulfur and room: one burn takes 100 mB Molten Sulfur (else 1 item of
 * the {@code createevenmorerecipes:sulfur} tag) per {@value #BURN_TICKS} ticks and makes {@value #SO2_PER_BURN} mB Sulfur
 * Dioxide; with {@value #OXYGEN_PER_BURN} mB Oxygen per burn it burns every {@value #OXYGEN_BURN_TICKS} ticks. The
 * burn is paid for when it starts, so the block stays lit for the whole burn. While lit the blockstate is KINDLED
 * (Heated) for Basins and machines above.
 */
public class SulfurBurnerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final TagKey<Item> SULFUR = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "sulfur"));

    public static final int FUEL_TANK = 2000;
    public static final int OXYGEN_TANK = 2000;
    public static final int GAS_TANK = 8000;
    public static final int BURN_TICKS = 40;
    public static final int OXYGEN_BURN_TICKS = 20;
    public static final int SULFUR_PER_BURN = 100;
    public static final int OXYGEN_PER_BURN = 50;
    public static final int SO2_PER_BURN = 400;

    public final FluidTank sulfurTank;
    public final FluidTank oxygenTank;
    public final FluidTank gasTank;
    public final ItemStackHandler fuelInv;
    private final IFluidHandler fluidHandler = new BurnerFluids();
    private final IItemHandler itemHandler;

    private int burnLeft;
    private boolean oxygenBurn;
    private boolean full;
    private boolean dirty;

    public SulfurBurnerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        sulfurTank = new FluidTank(FUEL_TANK, s -> s.getFluid() == ExpansionFluids.MOLTEN_SULFUR.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        oxygenTank = new FluidTank(OXYGEN_TANK, s -> s.getFluid() == ExpansionFluids.OXYGEN.source().get()) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        gasTank = new FluidTank(GAS_TANK) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fuelInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(SULFUR);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = fuelInv;
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public boolean isBurning() {
        return burnLeft > 0;
    }

    private boolean hasFuel() {
        return sulfurTank.getFluidAmount() >= SULFUR_PER_BURN || !fuelInv.getStackInSlot(0).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (burnLeft > 0)
            burnLeft--;
        if (burnLeft <= 0) {
            full = false;
            if (hasFuel()) {
                if (gasTank.getSpace() < SO2_PER_BURN || !gasTank.isEmpty() && !isSo2(gasTank.getFluid()))
                    full = true;
                else
                    startBurn();
            }
        }
        setLit(burnLeft > 0);
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private static boolean isSo2(FluidStack stack) {
        return stack.getFluid() == ExpansionFluids.SULFUR_DIOXIDE.source().get();
    }

    private void startBurn() {
        if (sulfurTank.getFluidAmount() >= SULFUR_PER_BURN)
            sulfurTank.drain(SULFUR_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
        else
            fuelInv.extractItem(0, 1, false);
        oxygenBurn = oxygenTank.getFluidAmount() >= OXYGEN_PER_BURN;
        if (oxygenBurn)
            oxygenTank.drain(OXYGEN_PER_BURN, IFluidHandler.FluidAction.EXECUTE);
        gasTank.fill(new FluidStack(ExpansionFluids.SULFUR_DIOXIDE.source().get(), SO2_PER_BURN), IFluidHandler.FluidAction.EXECUTE);
        burnLeft = oxygenBurn ? OXYGEN_BURN_TICKS : BURN_TICKS;
        dirty = true;
        setChanged();
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof SulfurBurnerBlock))
            return;
        HeatLevel want = lit ? HeatLevel.KINDLED : HeatLevel.NONE;
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != want)
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, want), 3);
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
        compound.putBoolean("OxygenBurn", oxygenBurn);
        compound.putBoolean("Full", full);
        compound.put("Sulfur", sulfurTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Oxygen", oxygenTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Gas", gasTank.writeToNBT(registries, new CompoundTag()));
        compound.put("Fuel", fuelInv.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        burnLeft = compound.getInt("BurnLeft");
        oxygenBurn = compound.getBoolean("OxygenBurn");
        full = compound.getBoolean("Full");
        sulfurTank.readFromNBT(registries, compound.getCompound("Sulfur"));
        oxygenTank.readFromNBT(registries, compound.getCompound("Oxygen"));
        gasTank.readFromNBT(registries, compound.getCompound("Gas"));
        fuelInv.deserializeNBT(registries, compound.getCompound("Fuel"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component state = burnLeft > 0
            ? Component.translatable(oxygenBurn ? "createevenmorerecipes.sulfur_burner.burning_oxygen" : "createevenmorerecipes.sulfur_burner.burning")
                .withStyle(ChatFormatting.GOLD)
            : full ? Component.translatable("createevenmorerecipes.sulfur_burner.full").withStyle(ChatFormatting.RED)
            : hasFuel() ? Component.translatable("createevenmorerecipes.sulfur_burner.idle").withStyle(ChatFormatting.GREEN)
            : Component.translatable("createevenmorerecipes.sulfur_burner.no_fuel").withStyle(ChatFormatting.RED);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.sulfur_burner.state", state))
            .withStyle(ChatFormatting.GRAY));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Three tanks: [0] Molten Sulfur (fill only), [1] Oxygen (fill only), [2] Sulfur Dioxide (drain only). */
    private class BurnerFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? sulfurTank.getFluid() : tank == 1 ? oxygenTank.getFluid() : gasTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? FUEL_TANK : tank == 1 ? OXYGEN_TANK : GAS_TANK;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? sulfurTank.isFluidValid(stack) : tank == 1 && oxygenTank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (sulfurTank.isFluidValid(resource))
                return sulfurTank.fill(resource, action);
            return oxygenTank.isFluidValid(resource) ? oxygenTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return gasTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return gasTank.drain(maxDrain, action);
        }
    }
}
