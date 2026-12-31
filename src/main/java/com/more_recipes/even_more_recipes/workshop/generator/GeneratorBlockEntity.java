package com.more_recipes.even_more_recipes.workshop.generator;

import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.BiomeTags;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import java.util.ArrayList;
import net.minecraft.network.chat.MutableComponent;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.millworks.instruments.AnemometerBlockEntity;
import com.more_recipes.even_more_recipes.util.InputOutputItemHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/** Burns what its {@link GeneratorSpec} says and turns the shaft. Fuel is taken in units: one item, or one second of fluid. */
public class GeneratorBlockEntity extends GeneratingKineticBlockEntity implements HeatDemander {

    private final GeneratorSpec spec;
    private final int factor;
    private final ItemStackHandler fuel;
    private final FluidTank tank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;
    private final ItemStackHandler ash;
    private final FluidTank exhaust;
    private int burnTime;
    private int exhaustTicks;
    private int freeRpm;
    private boolean powered;
    private boolean dirty;

    public GeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        GeneratorBlock block = (GeneratorBlock) state.getBlock();
        spec = block.spec();
        factor = block.factor();
        fuel = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return spec.itemTicks(stack) > 0;
            }

            @Override
            protected void onContentsChanged(int slot) {
                changed();
            }
        };
        tank = new FluidTank(Math.max(1, spec.tank() * factor), stack -> spec.fluidUse(stack) > 0) {
            @Override
            protected void onContentsChanged() {
                changed();
            }
        };
        ash = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                changed();
            }
        };
        exhaust = new FluidTank(GeneratorSpec.EXHAUST_TANK * factor) {
            @Override
            protected void onContentsChanged() {
                changed();
            }
        };
        itemHandler = spec.ash() == null ? new InsertOnlyItemHandler(fuel)
            : new InputOutputItemHandler(fuel, ash, stack -> spec.itemTicks(stack) > 0);
        fluidHandler = spec.exhaust() == null ? OneTankFluidHandler.fillOnly(tank) : new FuelAndExhaust(tank, exhaust, spec.tank() > 0);
    }

    private void changed() {
        dirty = true;
        setChanged();
    }

    public @Nullable IItemHandler itemHandler() {
        return spec.takesItems() ? itemHandler : null;
    }

    public @Nullable IFluidHandler fluidHandler() {
        return spec.tank() > 0 || spec.exhaust() != null ? fluidHandler : null;
    }

    /** The tank, the item fuel left and the burn time, for a Display Link. */
    List<MutableComponent> fuelLines() {
        List<MutableComponent> lines = new ArrayList<>();
        if (spec.tank() > 0)
            lines.add(DisplayKit.tank(tank));
        ItemStack stack = fuel.getStackInSlot(0);
        if (spec.takesItems())
            lines.add(stack.isEmpty() ? DisplayKit.empty() : Component.translatable("%s x%s", stack.getHoverName(), stack.getCount()));
        if (spec.exhaust() != null)
            lines.add(DisplayKit.tank(exhaust));
        if (burnTime > 0)
            lines.add(DisplayKit.timeLeft(burnTime));
        return lines;
    }

    /** Whether its exhaust or ash has nowhere to go: it stops, with its fuel kept. */
    public boolean choked() {
        return spec.exhaust() != null && exhaust.getSpace() < spec.exhaust().mbPerSecond() * factor
            || spec.ash() != null && ash.getStackInSlot(0).getCount() >= ash.getSlotLimit(0);
    }

    public boolean isRunning() {
        return !powered && (burnTime > 0 && !choked() || freeRpm > 0);
    }

    @Override
    public float getGeneratedSpeed() {
        if (!isRunning() || !(getBlockState().getBlock() instanceof GeneratorBlock))
            return 0;
        int rpm = Math.min(AllConfigs.server().kinetics.maxRotationSpeed.get(), burnTime > 0 && !choked() ? spec.rpm() : freeRpm);
        return convertToDirection(rpm, getBlockState().getValue(GeneratorBlock.HORIZONTAL_FACING));
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!hasSource() || getGeneratedSpeed() > getTheoreticalSpeed())
            updateGeneratedRotation();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        float before = getGeneratedSpeed();
        powered = level.hasNeighborSignal(worldPosition);
        if (spec.source() != GeneratorSpec.Source.NONE
            && Math.floorMod(level.getGameTime() + worldPosition.hashCode(), spec.source() == GeneratorSpec.Source.WIND ? 100 : 20) == 0)
            freeRpm = readSource();
        if (!powered && !choked()) {
            if (burnTime > 0) {
                burnTime--;
                if (spec.exhaust() != null && ++exhaustTicks >= 20) {
                    exhaustTicks = 0;
                    exhaust.fill(new FluidStack(BuiltInRegistries.FLUID.get(ResourceLocation.parse(spec.exhaust().match())),
                        spec.exhaust().mbPerSecond() * factor), IFluidHandler.FluidAction.EXECUTE);
                }
            }
            if (burnTime == 0)
                burnTime = takeUnit();
        }
        BlockState state = getBlockState();
        if (state.getValue(GeneratorBlock.LIT) != isRunning())
            level.setBlock(worldPosition, state.setValue(GeneratorBlock.LIT, isRunning()), Block.UPDATE_ALL);
        if (getGeneratedSpeed() != before) {
            updateGeneratedRotation();
            dirty = true;
        }
        if (dirty && level.getGameTime() % 10 == 0) {
            dirty = false;
            sendData();
        }
    }

    private int readSource() {
        if (spec.source() == GeneratorSpec.Source.WATER) {
            FluidState water = level.getFluidState(worldPosition.below());
            return water.is(Fluids.FLOWING_WATER) ? spec.rpm() : water.is(Fluids.WATER) ? spec.rpm() / 2 : 0;
        }
        if (spec.source() == GeneratorSpec.Source.SUBMERGED)
            return readSubmerged();
        if (spec.source() == GeneratorSpec.Source.WIND) {
            BlockPos above = worldPosition.above();
            boolean rain = level.isRaining() && level.getBiome(above).value().hasPrecipitation();
            int wind = AnemometerBlockEntity.rpmFor(SableCompat.toGlobal(level, worldPosition, worldPosition.getCenter()).y,
                level.canSeeSky(above), rain, rain && level.isThundering());
            return Math.round(spec.rpm() * wind / (float) AnemometerBlockEntity.MAX_RPM);
        }
        HeatLevel heat = BasinBlockEntity.getHeatLevelOf(level.getBlockState(worldPosition.below()));
        return !heat.isAtLeast(HeatLevel.FADING) ? 0
            : heat.isAtLeast(HeatLevel.SEETHING) ? spec.rpm() * GeneratorSpec.SUPERHEATED_FACTOR : spec.rpm();
    }

    /** Takes the next unit of fuel and returns the ticks it lasts, 0 without fuel. */
    /** Water above, below, in front and on both sides (4 of those 5; the back has the shaft). */
    private int readSubmerged() {
        Direction front = getBlockState().getValue(GeneratorBlock.HORIZONTAL_FACING);
        int wet = 0;
        boolean current = false;
        for (Direction side : new Direction[] {Direction.UP, Direction.DOWN, front, front.getClockWise(), front.getCounterClockWise()}) {
            FluidState water = level.getFluidState(worldPosition.relative(side));
            if (water.is(FluidTags.WATER)) {
                wet++;
                current |= !water.isSource();
            }
        }
        if (wet < 4)
            return 0;
        var biome = level.getBiome(BlockPos.containing(SableCompat.toGlobal(level, worldPosition, worldPosition.getCenter())));
        return current || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER) ? spec.rpm() : spec.rpm() / 2;
    }

    private int takeUnit() {
        ItemStack stack = fuel.getStackInSlot(0);
        int ticks = spec.itemTicks(stack) / factor;
        if (ticks > 0) {
            fuel.extractItem(0, 1, false);
            if (spec.ash() != null && level.random.nextFloat() < spec.ash().chance())
                ash.insertItem(0, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(spec.ash().item()))), false);
            return ticks;
        }
        int use = spec.fluidUse(tank.getFluid()) * factor;
        if (use <= 0 || tank.getFluidAmount() < use)
            return 0;
        tank.drain(use, IFluidHandler.FluidAction.EXECUTE);
        return 20;
    }

    @Override
    public HeatCondition heatDemand() {
        return spec.heat() && !powered ? HeatCondition.HEATED : HeatCondition.NONE;
    }

    /** Comparator: how full its fuel is; a heat engine gives 15 while it runs. */
    public int analog() {
        if (spec.tank() > 0)
            return tank.getFluidAmount() * 15 / tank.getCapacity();
        if (spec.takesItems())
            return ItemHandlerHelper.calcRedstoneFromInventory(fuel);
        return isRunning() ? 15 : 0;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, fuel);
        ItemHelper.dropContents(level, worldPosition, ash);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Fuel", fuel.serializeNBT(registries));
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        if (spec.ash() != null)
            compound.put("Ash", ash.serializeNBT(registries));
        if (spec.exhaust() != null)
            compound.put("Exhaust", exhaust.writeToNBT(registries, new CompoundTag()));
        compound.putInt("BurnTime", burnTime);
        compound.putInt("HeatRpm", freeRpm);
        compound.putBoolean("Powered", powered);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        fuel.deserializeNBT(registries, compound.getCompound("Fuel"));
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        burnTime = compound.getInt("BurnTime");
        freeRpm = compound.getInt("HeatRpm");
        if (compound.contains("Ash"))
            ash.deserializeNBT(registries, compound.getCompound("Ash"));
        if (compound.contains("Exhaust"))
            exhaust.readFromNBT(registries, compound.getCompound("Exhaust"));
        powered = compound.getBoolean("Powered");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        String status = powered ? "stopped" : isRunning() ? "running" : choked() ? "choked" : spec.takesItems() || spec.tank() > 0 ? "no_fuel"
            : switch (spec.source()) {
                case WIND -> "no_wind";
                case WATER -> "no_water";
                default -> "no_heat";
            };
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.generator_kit." + status))
            .withStyle(isRunning() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        if (!fuel.getStackInSlot(0).isEmpty())
            tooltip.add(Component.literal("    ").append(fuel.getStackInSlot(0).getHoverName()).append(" x" + fuel.getStackInSlot(0).getCount())
                .withStyle(ChatFormatting.GRAY));
        if (spec.tank() > 0)
            containedFluidTooltip(tooltip, isPlayerSneaking, tank);
        if (spec.exhaust() != null)
            containedFluidTooltip(tooltip, isPlayerSneaking, exhaust);
        return true;
    }
}
