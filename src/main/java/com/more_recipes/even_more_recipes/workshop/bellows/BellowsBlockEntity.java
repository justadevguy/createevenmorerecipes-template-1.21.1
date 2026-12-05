package com.more_recipes.even_more_recipes.workshop.bellows;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.mixin.AbstractFurnaceAccessor;
import com.more_recipes.even_more_recipes.mixin.BlazeBurnerFuelAccessor;
import com.more_recipes.even_more_recipes.mixin.CampfireAccessor;
import com.more_recipes.even_more_recipes.workshop.BurnerFluidFuel;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Bellows: a stress consumer ({@link #STRESS_IMPACT} SU per RPM) that blows into the block in front of it.
 * Strength is |RPM| / 256 (capped at 1). Each server tick, on what is in front:
 * <ul>
 * <li>vanilla furnaces, smokers and blast furnaces cook up to {@code 1 + COOK_BONUS}x faster, burn their fuel up to
 * {@code FUEL_SAVING} slower, and can burn liquid fuel from the Bellows's own tank;</li>
 * <li>campfires cook up to 4x faster;</li>
 * <li>Blaze Burners (and the Extreme one) burn their fuel up to 50% slower, and are never superheated by it;</li>
 * <li>a {@link BellowsTarget} block entity gets {@link BellowsTarget#onBellows}.</li>
 * </ul>
 */
public class BellowsBlockEntity extends KineticBlockEntity {

    /** Stress impact in SU per RPM. */
    public static final double STRESS_IMPACT = 2;
    /** The speed that counts as full blast. */
    public static final float MAX_RPM = 256;
    /** Extra cooking progress per tick at full blast, on top of the furnace's own 1 (so 4x in all). */
    public static final float COOK_BONUS = 3;
    /** Fraction of the usual fuel burn that is given back at full blast. */
    public static final float FUEL_SAVING = .5f;
    public static final int TANK_CAPACITY = 1000;

    /** What is in front of a Bellows (also used by the goggles on the client). */
    public enum Target { NONE, FURNACE, CAMPFIRE, BURNER, MACHINE }

    private final FluidTank tank = new FluidTank(TANK_CAPACITY, stack -> BurnerFluidFuel.fuelFor(stack) != null) {
        @Override
        protected void onContentsChanged() {
            tankDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler fluidHandler = new FillOnly();

    private boolean tankDirty;
    private float cookCarry;
    private float fuelCarry;
    /** Ticks until the next recipe lookup for oil firing (the lookup is the one expensive thing here). */
    private int oilCooldown;
    private boolean boostedFurnace;

    public BellowsBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING);
    }

    /** 0 to 1: |RPM| over 256. getSpeed() is 0 while the network is overstressed. */
    public float strength() {
        return Math.min(Math.abs(getSpeed()), MAX_RPM) / MAX_RPM;
    }

    public FluidTank tank() {
        return tank;
    }

    /** The fluid capability: fill-only, from every side except the nozzle and the shaft. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        if (side != null && side.getAxis() == facing().getAxis())
            return null;
        return fluidHandler;
    }

    /** What the block in front is, as far as the Bellows is concerned. */
    public static Target targetOf(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof BellowsTarget)
            return Target.MACHINE;
        if (be instanceof AbstractFurnaceBlockEntity)
            return Target.FURNACE;
        if (be instanceof CampfireBlockEntity)
            return Target.CAMPFIRE;
        if (be instanceof BlazeBurnerBlockEntity)
            return Target.BURNER;
        return Target.NONE;
    }

    // ---- Server tick ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (tankDirty && server.getGameTime() % 10 == 0) {
            tankDirty = false;
            sendData();
        }
        float strength = strength();
        if (strength <= 0)
            return;

        BlockPos frontPos = worldPosition.relative(facing());
        BlockEntity front = server.getBlockEntity(frontPos);
        boolean active = false;
        if (front instanceof AbstractFurnaceBlockEntity furnace)
            active = blowIntoFurnace(server, furnace, strength);
        else if (front instanceof CampfireBlockEntity campfire)
            active = blowIntoCampfire(server, frontPos, campfire, strength);
        else if (front instanceof BlazeBurnerBlockEntity burner)
            active = blowIntoBurner(burner, strength);
        if (front instanceof BellowsTarget target) {
            target.onBellows(strength);
            active = true;
        }

        long time = server.getGameTime();
        if (active && time % 5 == 0)
            puff(server, strength);
        if (boostedFurnace && time % 20 == 0) {
            boostedFurnace = false;
            FanAdvancements.awardNear(server, worldPosition.getCenter(), "workshop/bellows");
        }
    }

    /** A few puffs of air at the nozzle. */
    private void puff(ServerLevel server, float strength) {
        Direction facing = facing();
        double x = worldPosition.getX() + .5 + facing.getStepX() * .6;
        double y = worldPosition.getY() + .5 + facing.getStepY() * .6;
        double z = worldPosition.getZ() + .5 + facing.getStepZ() * .6;
        server.sendParticles(ParticleTypes.CLOUD, x, y, z, 0, facing.getStepX(), facing.getStepY(), facing.getStepZ(),
            .05 + .1 * strength);
    }

    /** Whole units out of a fractional carry. */
    private static int take(float carry, float add, boolean cook, BellowsBlockEntity be) {
        float total = carry + add;
        int whole = (int) total;
        if (cook)
            be.cookCarry = total - whole;
        else
            be.fuelCarry = total - whole;
        return whole;
    }

    private boolean blowIntoFurnace(ServerLevel server, AbstractFurnaceBlockEntity furnace, float strength) {
        AbstractFurnaceAccessor access = (AbstractFurnaceAccessor) furnace;
        oilFire(server, furnace, access);

        int litTime = access.createevenmorerecipes$getLitTime();
        if (litTime <= 0)
            return false;

        // Fuel: give back part of every tick's burn (litTime never goes above litDuration).
        int give = take(fuelCarry, FUEL_SAVING * strength, false, this);
        if (give > 0)
            access.createevenmorerecipes$setLitTime(
                Math.min(litTime + give, Math.max(litTime, access.createevenmorerecipes$getLitDuration())));

        // Cooking: vanilla finishes when the progress EQUALS the total, so stop one short and let it tick over.
        int progress = access.createevenmorerecipes$getCookingProgress();
        int total = access.createevenmorerecipes$getCookingTotalTime();
        if (progress <= 0 || total <= 0)
            return true;
        int extra = Math.min(take(cookCarry, COOK_BONUS * strength, true, this), total - 1 - progress);
        if (extra > 0) {
            access.createevenmorerecipes$setCookingProgress(progress + extra);
            boostedFurnace = true;
        }
        return true;
    }

    /**
     * Burns liquid fuel from the tank in a furnace that has something to smelt and no fuel of its own, when it is
     * unlit or about to run out. 100 mB of Plant Oil burns for 400 ticks, as in a Blaze Burner.
     */
    private void oilFire(ServerLevel server, AbstractFurnaceBlockEntity furnace, AbstractFurnaceAccessor access) {
        if (tank.isEmpty() || access.createevenmorerecipes$getLitTime() > 2 || !furnace.getItem(1).isEmpty()
            || furnace.getItem(0).isEmpty())
            return;
        if (oilCooldown > 0) {
            oilCooldown--;
            return;
        }
        BurnerFluidFuel.Fuel fuel = BurnerFluidFuel.fuelFor(tank.getFluid());
        if (fuel == null || !canSmelt(server, furnace, access)) {
            oilCooldown = 20;
            return;
        }
        int amount = Math.min(tank.getFluidAmount(), fuel.amount());
        int ticks = (int) ((long) amount * fuel.burnTicks() / fuel.amount());
        if (ticks <= 0)
            return;
        tank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        int litTime = Math.max(0, access.createevenmorerecipes$getLitTime()) + ticks;
        access.createevenmorerecipes$setLitTime(litTime);
        access.createevenmorerecipes$setLitDuration(litTime);
        BlockState state = furnace.getBlockState();
        if (state.hasProperty(AbstractFurnaceBlock.LIT) && !state.getValue(AbstractFurnaceBlock.LIT))
            server.setBlock(furnace.getBlockPos(), state.setValue(AbstractFurnaceBlock.LIT, true), Block.UPDATE_ALL);
        furnace.setChanged();
    }

    /** Whether the furnace's input has a smelting recipe whose result fits the output slot. */
    @SuppressWarnings("unchecked")
    private static boolean canSmelt(ServerLevel server, AbstractFurnaceBlockEntity furnace, AbstractFurnaceAccessor access) {
        ItemStack input = furnace.getItem(0);
        RecipeType<AbstractCookingRecipe> type = (RecipeType<AbstractCookingRecipe>) access.createevenmorerecipes$getRecipeType();
        Optional<RecipeHolder<AbstractCookingRecipe>> recipe = server.getRecipeManager()
            .getRecipeFor(type, new SingleRecipeInput(input), server);
        if (recipe.isEmpty())
            return false;
        ItemStack result = recipe.get().value().assemble(new SingleRecipeInput(input), server.registryAccess());
        if (result.isEmpty())
            return false;
        ItemStack output = furnace.getItem(2);
        if (output.isEmpty())
            return true;
        if (!ItemStack.isSameItemSameComponents(output, result))
            return false;
        return output.getCount() + result.getCount() <= Math.min(furnace.getMaxStackSize(), output.getMaxStackSize());
    }

    private boolean blowIntoCampfire(ServerLevel server, BlockPos pos, CampfireBlockEntity campfire, float strength) {
        BlockState state = server.getBlockState(pos);
        if (!state.hasProperty(CampfireBlock.LIT) || !state.getValue(CampfireBlock.LIT))
            return false;
        CampfireAccessor access = (CampfireAccessor) campfire;
        int[] progress = access.createevenmorerecipes$getCookingProgress();
        int[] time = access.createevenmorerecipes$getCookingTime();
        NonNullList<ItemStack> items = campfire.getItems();
        int extra = take(cookCarry, COOK_BONUS * strength, true, this);
        boolean cooking = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).isEmpty() || time[i] <= 0)
                continue;
            cooking = true;
            // Vanilla finishes at progress >= time on its own tick: stop one short.
            int add = Math.min(extra, time[i] - 1 - progress[i]);
            if (add > 0) {
                progress[i] += add;
                boostedFurnace = true;
            }
        }
        return cooking;
    }

    private boolean blowIntoBurner(BlazeBurnerBlockEntity burner, float strength) {
        if (burner.isCreative() || burner.getActiveFuel() == FuelType.NONE)
            return false;
        int remaining = burner.getRemainingBurnTime();
        if (remaining <= 0)
            return false;
        int give = take(fuelCarry, FUEL_SAVING * strength, false, this);
        if (give > 0)
            ((BlazeBurnerFuelAccessor) burner)
                .createevenmorerecipes$setRemainingBurnTime(
                    Math.min(BlazeBurnerBlockEntity.MAX_HEAT_CAPACITY, remaining + give));
        return true;
    }

    // ---- Saving, goggles -----------------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        float strength = strength();
        Target target = level == null ? Target.NONE : targetOf(level, worldPosition.relative(facing()));
        if (target == Target.NONE) {
            line(tooltip, Component.translatable("createevenmorerecipes.bellows.nothing").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            line(tooltip, Component.translatable("createevenmorerecipes.bellows.blowing_into",
                level.getBlockState(worldPosition.relative(facing())).getBlock().getName()).withStyle(ChatFormatting.GRAY));
            if (strength <= 0) {
                line(tooltip, Component.translatable("createevenmorerecipes.bellows.not_turning").withStyle(ChatFormatting.GOLD));
            } else {
                if (target == Target.FURNACE || target == Target.CAMPFIRE)
                    line(tooltip, Component.translatable("createevenmorerecipes.bellows.cooking",
                        String.format(Locale.ROOT, "%.1f", 1 + COOK_BONUS * strength)).withStyle(ChatFormatting.GREEN));
                if (target != Target.MACHINE && target != Target.CAMPFIRE)
                    line(tooltip, Component.translatable("createevenmorerecipes.bellows.fuel",
                        Math.round(FUEL_SAVING * strength * 100)).withStyle(ChatFormatting.GREEN));
                if (target == Target.MACHINE)
                    line(tooltip, Component.translatable("createevenmorerecipes.bellows.blast",
                        Math.round(strength * 100)).withStyle(ChatFormatting.GREEN));
            }
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static void line(List<Component> tooltip, Component text) {
        tooltip.add(Component.literal("    ").append(text));
    }

    /** A tank that pipes can fill with burner fuels and nothing can drain. */
    private final class FillOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return TANK_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return tank.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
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
