package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** The Lubricator Arm's tank and oiling ({@link LubricatorArmBlock}); it acts only when a trolley is handed into it. */
public class LubricatorArmBlockEntity extends RailPartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 2000;
    /** mB one oiling uses. */
    public static final int PER_TROLLEY = 10;

    private SmartFluidTankBehaviour tank;
    private long oiled;

    public LubricatorArmBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        tank = SmartFluidTankBehaviour.single(this, CAPACITY).forbidExtraction();
        tank.getPrimaryHandler().setValidator(Lubricant::isLubricant);
        behaviours.add(tank);
    }

    public IFluidHandler fluidHandler() {
        return tank.getCapability();
    }

    public long oiled() {
        return oiled;
    }

    public FluidStack fluid() {
        return tank.getPrimaryHandler().getFluid();
    }

    public int tankSignal() {
        int amount = fluid().getAmount();
        return amount == 0 ? 0 : Math.max(1, amount * 15 / CAPACITY);
    }

    @Override
    protected void onEnter(TubeItem item) {
        super.onEnter(item);
        if (getBlockState().getValue(RailPartBlock.POWERED) || !(item.stack.getItem() instanceof TrolleyItem))
            return;
        FluidStack held = fluid();
        Lubricant lubricant = Lubricant.forFluid(held);
        if (lubricant == null || held.getAmount() < PER_TROLLEY)
            return;
        TrolleyCondition.Grade grade = TrolleyCondition.grade(lubricant);
        if (!TrolleyCondition.wants(item.stack, grade))
            return;
        tank.getPrimaryHandler().drain(PER_TROLLEY, IFluidHandler.FluidAction.EXECUTE);
        TrolleyCondition.lubricate(item.stack, grade);
        oiled++;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("Oiled", oiled);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        oiled = tag.getLong("Oiled");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        FluidStack held = fluid();
        tooltip.add(Component.literal("    ").append(held.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.lubricator.empty")
            : Component.translatable("createevenmorerecipes.trolley.lubricator.tank", held.getAmount(), CAPACITY, held.getHoverName()))
            .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.lubricator.oiled", oiled))
            .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
