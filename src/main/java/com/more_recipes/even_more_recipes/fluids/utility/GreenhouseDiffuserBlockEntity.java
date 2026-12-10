package com.more_recipes.even_more_recipes.fluids.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.millworks.gas.GasTank;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Consumes Carbon Dioxide or Ammonia ({@value #GAS_PER_CYCLE} mB every {@value #DRAIN_INTERVAL} ticks) to trigger
 * extra random-tick growth rolls on crops, saplings, and {@code #createevenmorerecipes:fan_growable} blocks within
 * radius {@value #RADIUS} every {@value #TICK_INTERVAL} ticks. Ammonia grants double the growth rolls of CO2.
 */
public class GreenhouseDiffuserBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int TICK_INTERVAL = 20;
    public static final int DRAIN_INTERVAL = 40;
    public static final int GAS_PER_CYCLE = 10;
    public static final int RADIUS = 4;

    private static final TagKey<Block> FAN_GROWABLE = TagKey.create(Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "fan_growable"));

    private final FluidTank tank;
    private final IFluidHandler handler;
    private int drainTicks;

    public GreenhouseDiffuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, GreenhouseDiffuserBlockEntity::isAcceptedGas) {
            @Override
            protected void onContentsChanged() {
                setChanged();
                refreshState();
            }
        };
        handler = new GasTank.FillOnly(tank);
    }

    public static boolean isAcceptedGas(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        Fluid f = stack.getFluid();
        return f == ExpansionFluids.CARBON_DIOXIDE.source().get()
            || f == ExpansionFluids.CARBON_DIOXIDE.flowing().get()
            || isAmmonia(f);
    }

    private static boolean isAmmonia(Fluid f) {
        return f == ExpansionFluids.AMMONIA.source().get() || f == ExpansionFluids.AMMONIA.flowing().get();
    }

    public IFluidHandler fluidHandler() {
        return handler;
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel server))
            return;
        boolean active = !level.hasNeighborSignal(worldPosition) && tank.getFluidAmount() >= GAS_PER_CYCLE;
        refreshState();
        if (!active)
            return;

        if (++drainTicks >= DRAIN_INTERVAL) {
            drainTicks = 0;
            tank.drain(GAS_PER_CYCLE, IFluidHandler.FluidAction.EXECUTE);
        }
        if (server.getGameTime() % TICK_INTERVAL != 0)
            return;

        boolean ammonia = isAmmonia(tank.getFluid().getFluid());
        int rolls = ammonia ? 12 : 6;
        for (int i = 0; i < rolls; i++) {
            int dx = server.random.nextInt(RADIUS * 2 + 1) - RADIUS;
            int dy = server.random.nextInt(4) - 1;
            int dz = server.random.nextInt(RADIUS * 2 + 1) - RADIUS;
            BlockPos p = worldPosition.offset(dx, dy, dz);
            if (!server.isLoaded(p))
                continue;
            BlockState s = server.getBlockState(p);
            if (s.is(BlockTags.CROPS) || s.is(BlockTags.SAPLINGS) || s.is(FAN_GROWABLE)
                || (s.getBlock() instanceof BonemealableBlock && s.isRandomlyTicking())) {
                s.randomTick(server, p, server.random);
            }
        }
    }

    private void refreshState() {
        if (level == null || level.isClientSide)
            return;
        boolean lit = !level.hasNeighborSignal(worldPosition) && tank.getFluidAmount() >= GAS_PER_CYCLE;
        BlockState state = getBlockState();
        if (state.getValue(GreenhouseDiffuserBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(GreenhouseDiffuserBlock.LIT, lit), Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("DrainTicks", drainTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        drainTicks = tag.getInt("DrainTicks");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String key = "createevenmorerecipes.fluids.greenhouse_diffuser.";
        if (getBlockState().getValue(GreenhouseDiffuserBlock.LIT))
            tooltip.add(Component.literal("    ").append(Component.translatable(
                isAmmonia(tank.getFluid().getFluid()) ? key + "ammonia" : key + "co2").withStyle(ChatFormatting.GREEN)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY)));
        containedFluidTooltip(tooltip, isPlayerSneaking, handler);
        return true;
    }
}
