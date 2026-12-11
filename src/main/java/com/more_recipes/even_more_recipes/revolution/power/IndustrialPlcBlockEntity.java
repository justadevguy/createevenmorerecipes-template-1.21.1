package com.more_recipes.even_more_recipes.revolution.power;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Industrial PLC BE: checks adjacent fluid tanks and kinetic blocks every 10 ticks; powers redstone if fill% or stress% >= threshold.
 */
public class IndustrialPlcBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private ScrollValueBehaviour threshold;
    private int lastPct;
    private int scanTimer;

    public IndustrialPlcBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        threshold = new ScrollValueBehaviour(
            Component.translatable("createevenmorerecipes.industrial_plc.threshold"),
            this,
            new CenteredSideValueBoxTransform((state, dir) -> dir.getAxis().isHorizontal())
        );
        threshold.between(10, 100);
        threshold.value = 80;
        behaviours.add(threshold);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++scanTimer < 10) {
            return;
        }
        scanTimer = 0;
        int maxPct = 0;
        for (Direction dir : Direction.values()) {
            BlockPos adj = worldPosition.relative(dir);
            IFluidHandler fh = level.getCapability(Capabilities.FluidHandler.BLOCK, adj, dir.getOpposite());
            if (fh != null && fh.getTanks() > 0 && fh.getTankCapacity(0) > 0) {
                int pct = (int) ((fh.getFluidInTank(0).getAmount() * 100L) / fh.getTankCapacity(0));
                if (pct > maxPct) {
                    maxPct = pct;
                }
            }
            BlockEntity be = level.getBlockEntity(adj);
            if (be instanceof KineticBlockEntity kbe && kbe.isOverStressed()) {
                maxPct = 100;
            }
        }
        lastPct = maxPct;
        int target = threshold != null ? threshold.getValue() : 80;
        boolean powered = maxPct >= target;
        if (getBlockState().getValue(IndustrialPlcBlock.POWERED) != powered) {
            level.setBlock(worldPosition, getBlockState().setValue(IndustrialPlcBlock.POWERED, powered), 3);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("  Peak Load/Fill: " + lastPct + "%").withStyle(ChatFormatting.AQUA));
        return true;
    }
}
