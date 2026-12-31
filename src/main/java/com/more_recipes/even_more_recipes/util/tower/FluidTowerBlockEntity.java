package com.more_recipes.even_more_recipes.util.tower;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.IFluidTank;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A connected fluid tank: the controller owns the one tank, which Create's handler hands out again when the structure splits. */
public class FluidTowerBlockEntity extends TowerBlockEntity implements IMultiBlockEntityContainer.Fluid {

    private final FluidTank tank;

    public FluidTowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(spec().perBlock(), stack -> spec().acceptsFluid(stack)) {
            @Override
            protected void onContentsChanged() {
                contentsChanged();
            }
        };
    }

    /** The shared tank, from any block of the structure. */
    public IFluidHandler fluidHandler() {
        return getControllerBE() instanceof FluidTowerBlockEntity ctrl ? ctrl.tank : tank;
    }

    @Override
    public float fillRatio() {
        return tank.getCapacity() == 0 ? 0 : (float) tank.getFluidAmount() / tank.getCapacity();
    }

    @Override
    public ItemInteractionResult click(ItemStack stack, Player player, InteractionHand hand) {
        if (FluidUtil.getFluidHandler(stack).isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            FluidUtil.interactWithFluidHandler(player, hand, fluidHandler());
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void addContents(List<Component> tooltip) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.tower.fluid",
            tank.getFluidAmount(), tank.getCapacity()).withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.literal("    ").append(tank.isEmpty()
            ? Component.translatable("createevenmorerecipes.tower.empty").withStyle(ChatFormatting.DARK_GRAY)
            : tank.getFluid().getHoverName().copy().withStyle(ChatFormatting.GRAY)));
    }

    @Override
    public void removeController(boolean keepContents) {
        if (level != null && !level.isClientSide() && !keepContents)
            applyTankSize(1);
        super.removeController(keepContents);
    }

    /**
     * Create's merge can split a smaller structure after it emptied some of that structure's blocks, which hands fluid back into
     * them. Only the controller's tank is seen and saved, so the controller collects it once the merge is done.
     */
    @Override
    public void notifyMultiUpdated() {
        super.notifyMultiUpdated();
        if (level == null || level.isClientSide || !isController())
            return;
        for (FluidTowerBlockEntity part : parts(FluidTowerBlockEntity.class)) {
            if (part == this || part.tank.isEmpty())
                continue;
            int moved = tank.fill(part.tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
            part.tank.drain(moved, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override
    public boolean hasTank() {
        return true;
    }

    @Override
    public int getTankSize(int index) {
        return spec().perBlock();
    }

    @Override
    public void setTankSize(int index, int blocks) {
        applyTankSize(blocks);
    }

    private void applyTankSize(int blocks) {
        tank.setCapacity(blocks * spec().perBlock());
        int overflow = tank.getFluidAmount() - tank.getCapacity();
        if (overflow > 0)
            tank.drain(overflow, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public IFluidTank getTank(int index) {
        return tank;
    }

    @Override
    public FluidStack getFluid(int index) {
        return tank.getFluid().copy();
    }

    @Override
    protected void writeContents(CompoundTag compound, HolderLookup.Provider registries) {
        if (isController())
            compound.put("TankContent", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void readContents(CompoundTag compound, HolderLookup.Provider registries) {
        if (!isController())
            return;
        tank.setCapacity(blocks() * spec().perBlock());
        tank.readFromNBT(registries, compound.getCompound("TankContent"));
        if (tank.getSpace() < 0)
            tank.drain(-tank.getSpace(), IFluidHandler.FluidAction.EXECUTE);
    }
}
