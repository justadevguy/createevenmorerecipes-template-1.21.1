package com.more_recipes.even_more_recipes.millworks.steam;

import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.api.SteamConsumers;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.minecraft.resources.ResourceLocation;

/**
 * The Vertical Boiler's block entity (lower half): one fuel slot (any furnace fuel; coke burns twice as long) and a
 * {@value #TANK_CAPACITY} mB water tank. While it has burn time and at least {@value #WATER_PER_TICK} mB of water it is
 * lit and boils {@value #WATER_PER_TICK} mB per tick, and is a steam source of power {@value #POWER} for the Millworks
 * consumers on its sides, shared equally. It never drives Create Steam Engines.
 */
public class VerticalBoilerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BuffHeater {

    public static final int TANK_CAPACITY = 4000;
    public static final int WATER_PER_TICK = 10;
    /** Steam power the boiler gives in total (boiler levels), split between the consumers on its sides. */
    public static final float POWER = 4f;
    /** Coke ({@code #createevenmorerecipes:coke}, {@code #c:coal_coke}) burns this many times its furnace time. */
    public static final int COKE_BURN_FACTOR = 2;

    private static final TagKey<Item> COKE = TagKey.create(net.minecraft.core.registries.Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "coke"));
    private static final TagKey<Item> COAL_COKE = TagKey.create(net.minecraft.core.registries.Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath("c", "coal_coke"));

    // Assigned after super(): Create's constructor runs addBehaviours before this class's fields exist.
    private final ItemStackHandler fuel;
    private final FluidTank water;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    private int burnTime;
    private boolean dirty;

    public VerticalBoilerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        fuel = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isFuel(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        water = new FluidTank(TANK_CAPACITY, stack -> stack.getFluid() == Fluids.WATER) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new InsertOnlyItems();
        fluidHandler = new FillOnlyTank();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    // ---- Fuel -------------------------------------------------------------------------------------------------

    public static int burnTimeOf(ItemStack stack) {
        if (stack.isEmpty())
            return 0;
        int burn = stack.getBurnTime(RecipeType.SMELTING);
        if (burn > 0 && (stack.is(COKE) || stack.is(COAL_COKE)))
            burn *= COKE_BURN_FACTOR;
        return burn;
    }

    public static boolean isFuel(ItemStack stack) {
        return burnTimeOf(stack) > 0;
    }

    public ItemStackHandler fuelSlot() {
        return fuel;
    }

    /** The unrestricted tank (hand filling); pipes get {@link #fluidHandler()}. */
    public FluidTank internalTank() {
        return water;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public boolean isLit() {
        return getBlockState().getValue(VerticalBoilerBlock.LIT);
    }

    /** Burn time left in the current item plus everything in the slot, in ticks. */
    public long remainingTicks() {
        ItemStack stack = fuel.getStackInSlot(0);
        return Math.max(burnTime, 0) + (long) stack.getCount() * burnTimeOf(stack);
    }

    // ---- Steam source -----------------------------------------------------------------------------------------

    /** Consumers attached to the lower half at {@code pos}. */
    public static int consumersAt(Level level, BlockPos pos) {
        int n = 0;
        for (Direction d : Direction.values()) {
            BlockPos at = pos.relative(d);
            BlockState state = level.getBlockState(at);
            if (SteamConsumers.isConsumer(state) && SteamConsumers.sourcePos(at, state).equals(pos))
                n++;
        }
        return n;
    }

    /** The {@link SteamConsumers.SteamSource} of the Vertical Boiler: its power split by the consumers it feeds. */
    public static float powerFor(Level level, BlockPos sourcePos, BlockPos consumerPos) {
        BlockState state = level.getBlockState(sourcePos);
        if (!state.hasProperty(VerticalBoilerBlock.LIT) || !state.getValue(VerticalBoilerBlock.LIT)
            || state.getValue(VerticalBoilerBlock.HALF) != DoubleBlockHalf.LOWER)
            return 0;
        return POWER / Math.max(1, consumersAt(level, sourcePos));
    }

    // ---- Burning ----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (burnTime <= 0 && water.getFluidAmount() >= WATER_PER_TICK) {
            ItemStack stack = fuel.getStackInSlot(0);
            int burn = burnTimeOf(stack);
            if (burn > 0) {
                ItemStack remainder = stack.getCraftingRemainingItem();
                stack = stack.copy();
                stack.shrink(1);
                fuel.setStackInSlot(0, stack);
                burnTime = burn;
                if (!remainder.isEmpty())
                    Block.popResource(level, worldPosition, remainder);
                dirty = true;
            }
        }

        boolean lit = burnTime > 0 && water.getFluidAmount() >= WATER_PER_TICK;
        if (lit) {
            if (MachineBuffs.burnStep(this)) // Maintenance Fuel Economy
                burnTime--;
            water.drain(WATER_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
        }
        setLit(lit);
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!state.hasProperty(VerticalBoilerBlock.LIT) || state.getValue(VerticalBoilerBlock.LIT) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(VerticalBoilerBlock.LIT, lit), Block.UPDATE_ALL);
        BlockPos upper = worldPosition.above();
        BlockState upperState = level.getBlockState(upper);
        if (upperState.is(state.getBlock()))
            level.setBlock(upper, upperState.setValue(VerticalBoilerBlock.LIT, lit), Block.UPDATE_ALL);
        dirty = true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuel);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Fuel", fuel.serializeNBT(registries));
        compound.put("Water", water.writeToNBT(registries, new CompoundTag()));
        compound.putInt("BurnTime", burnTime);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        fuel.deserializeNBT(registries, compound.getCompound("Fuel"));
        water.readFromNBT(registries, compound.getCompound("Water"));
        burnTime = compound.getInt("BurnTime");
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.millworks.vertical_boiler.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable(key + "status", Component.translatable(key + (isLit() ? "lit" : "cold"))
            .withStyle(isLit() ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY)), ChatFormatting.GRAY));
        long seconds = remainingTicks() / 20;
        tooltip.add(line(Component.translatable(key + "burn_time",
            Component.literal(seconds + "s").withStyle(seconds > 0 ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY)), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable(key + "water",
            Component.literal(water.getFluidAmount() + " / " + TANK_CAPACITY + " mB").withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY));
        int consumers = level == null ? 0 : consumersAt(level, worldPosition);
        tooltip.add(line(Component.translatable(key + "consumers", Component.literal(String.valueOf(consumers)).withStyle(ChatFormatting.AQUA)),
            ChatFormatting.GRAY));
        float each = isLit() ? POWER / Math.max(1, consumers) : 0;
        tooltip.add(line(Component.translatable(key + "power", Component.literal(trim(each)).withStyle(ChatFormatting.AQUA)),
            ChatFormatting.GRAY));
        return true;
    }

    static String trim(float value) {
        return value == Math.floor(value) ? String.valueOf((int) value) : String.format("%.1f", value);
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Fuel goes in from every side; nothing comes out. */
    private class InsertOnlyItems implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return fuel.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return fuel.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return fuel.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return fuel.isItemValid(slot, stack);
        }
    }

    /** Water goes in (pipes, from every side but the top); nothing is drained. */
    private class FillOnlyTank implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return water.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return water.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return water.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return water.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
