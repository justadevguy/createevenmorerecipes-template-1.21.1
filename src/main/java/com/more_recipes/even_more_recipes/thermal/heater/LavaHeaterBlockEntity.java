package com.more_recipes.even_more_recipes.thermal.heater;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Lava Heater's lava tank and burn logic. The block is KINDLED whenever the tank holds lava, so a recipe waiting
 * for Heated can start. Lava is only burnt while there is work: the basin above waits for Heated
 * ({@link HeatDemand}), or the tank above is a boiler running steam engines. 1000 mB lasts 2400 ticks of work
 * (25 mB every 60 ticks). A Superheated demand neither uses nor burns lava, as the heater can't serve it.
 */
public class LavaHeaterBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    /** 25 mB every 60 ticks of work: 1000 mB lasts 2400 ticks. */
    public static final int DRAIN_AMOUNT = 25;
    public static final int DRAIN_INTERVAL = 60;
    /** How often the work is looked up (a basin probe is not free). */
    public static final int CHECK_INTERVAL = 20;

    /** What the heater is doing, for the goggle text. */
    public enum Work { IDLE, BASIN, BOILER, BLOCKED }

    // Set from addBehaviours, which runs inside the super constructor: no field initialiser.
    private SmartFluidTankBehaviour tank;

    private int workTicks;
    private int checkCooldown;
    private Work work = Work.IDLE;

    public LavaHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<LavaHeaterBlockEntity> type) {
        // Fill only (the tank forbids extraction), and only lava (its validator).
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.tank.getCapability());
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, CAPACITY).forbidExtraction();
        tank.getPrimaryHandler().setValidator(fluid -> fluid.is(FluidTags.LAVA));
        behaviours.add(tank);
    }

    public SmartFluidTank lava() {
        return tank.getPrimaryHandler();
    }

    public Work work() {
        return work;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        int amount = lava().getFluidAmount();
        setLit(amount > 0);
        if (amount <= 0) {
            workTicks = 0;
            checkCooldown = 0;
            setWork(Work.IDLE);
            return;
        }

        if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            setWork(findWork());
        }
        if (work != Work.BASIN && work != Work.BOILER) {
            workTicks = 0;
            return;
        }
        if (++workTicks >= DRAIN_INTERVAL) {
            workTicks = 0;
            lava().drain(DRAIN_AMOUNT, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private Work findWork() {
        // A boiler above with engines to run.
        if (level.getBlockEntity(worldPosition.above()) instanceof FluidTankBlockEntity tankAbove) {
            FluidTankBlockEntity controller = tankAbove.getControllerBE();
            if (controller != null && controller.boiler != null && controller.boiler.attachedEngines > 0) {
                // Boilers of the compressed and Blazesteel tiers ignore every heat but Ultra: don't burn lava for them.
                FluidTier tier = ((TieredBoiler) controller.boiler).createevenmorerecipes$getTier();
                return tier != null && tier.needsUltraHeat() ? Work.BLOCKED : Work.BOILER;
            }
            return Work.IDLE;
        }
        // A machine above that can say what it needs (the Extruder) is asked; otherwise a Basin and its operator are.
        HeatCondition demand = level.getBlockEntity(worldPosition.above()) instanceof HeatDemander machine
            ? machine.heatDemand() : HeatDemand.required(level, worldPosition);
        if (demand == HeatCondition.HEATED)
            return Work.BASIN;
        return demand == HeatCondition.SUPERHEATED ? Work.BLOCKED : Work.IDLE;
    }

    private void setWork(Work newWork) {
        if (work == newWork)
            return;
        work = newWork;
        notifyUpdate();
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof LavaHeaterBlock) || LavaHeaterBlock.isLit(state) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, lit ? HeatLevel.KINDLED : HeatLevel.NONE),
            3);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("WorkTicks", workTicks);
        if (clientPacket)
            compound.putInt("Work", work.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        workTicks = compound.getInt("WorkTicks");
        if (clientPacket)
            work = Work.values()[Math.min(compound.getInt("Work"), Work.values().length - 1)];
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.lava_heater")));
        int amount = lava().getFluidAmount();
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.lava_heater.lava").withStyle(ChatFormatting.GRAY))
            .space()
            .add(CreateLang.number(amount).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.GOLD))
            .text(ChatFormatting.GRAY, " / ")
            .add(CreateLang.number(CAPACITY).add(CreateLang.translate("generic.unit.millibuckets")).style(ChatFormatting.DARK_GRAY))
            .forGoggles(tooltip, 1);

        String status;
        ChatFormatting color;
        if (amount <= 0) {
            status = "empty";
            color = ChatFormatting.RED;
        } else if (work == Work.BASIN || work == Work.BOILER) {
            status = "burning";
            color = ChatFormatting.GOLD;
        } else {
            status = "ready";
            color = ChatFormatting.GREEN;
        }
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.lava_heater.status").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.lava_heater.status." + status).withStyle(color))
            .forGoggles(tooltip, 1);

        if (amount > 0 && work != Work.IDLE) {
            tooltip.add(Component.literal("     ").append(
                Component.translatable("createevenmorerecipes.lava_heater.work." + work.name().toLowerCase())
                    .withStyle(work == Work.BLOCKED ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY)));
        }
        return true;
    }
}
