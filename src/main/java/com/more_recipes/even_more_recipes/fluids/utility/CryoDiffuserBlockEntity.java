package com.more_recipes.even_more_recipes.fluids.utility;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Cryo Diffuser: accepts Dry Ice (1 item = {@value #DRY_ICE_TICKS} ticks) or Liquid Nitrogen ({@value #LN2_MB} mB per
 * {@value #LN2_TICKS} ticks). Freezes open water sources within radius {@value #RADIUS}, extinguishes burning entities,
 * and boosts adjacent Bulk Freezing fan segments.
 */
public class CryoDiffuserBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int DRY_ICE_TICKS = 400;
    public static final int LN2_MB = 10;
    public static final int LN2_TICKS = 20;
    public static final int EFFECT_INTERVAL = 20;
    public static final int RADIUS = 3;

    private final FluidTank tank;
    private final IFluidHandler fillOnly;
    private final ItemStackHandler dryIceInv;
    private int burnTicks;

    public CryoDiffuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, CryoDiffuserBlockEntity::isLiquidNitrogen) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        fillOnly = new FillOnlyTank();
        dryIceInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(ExpansionItems.DRY_ICE.get());
            }

            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }
        };
    }

    public static boolean isLiquidNitrogen(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        Fluid f = stack.getFluid();
        return f == ExpansionFluids.LIQUID_NITROGEN.source().get()
            || f == ExpansionFluids.LIQUID_NITROGEN.flowing().get();
    }

    public IFluidHandler fluidHandler() {
        return fillOnly;
    }

    public IItemHandler itemHandler() {
        return dryIceInv;
    }

    public boolean insertDryIce(ItemStack stack, boolean creative) {
        if (!stack.is(ExpansionItems.DRY_ICE.get()))
            return false;
        ItemStack rest = ItemHandlerHelper.insertItemStacked(dryIceInv, stack.copy(), false);
        if (rest.getCount() == stack.getCount())
            return false;
        if (!creative)
            stack.setCount(rest.getCount());
        return true;
    }

    public ItemStack takeDryIce() {
        ItemStack s = dryIceInv.getStackInSlot(0);
        return s.isEmpty() ? ItemStack.EMPTY : dryIceInv.extractItem(0, s.getCount(), false);
    }

    public void dropItems() {
        if (level != null)
            ItemHelper.dropContents(level, worldPosition, dryIceInv);
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel server))
            return;
        boolean powered = level.hasNeighborSignal(worldPosition);
        if (!powered) {
            if (burnTicks <= 0) {
                if (!dryIceInv.getStackInSlot(0).isEmpty()) {
                    dryIceInv.extractItem(0, 1, false);
                    burnTicks = DRY_ICE_TICKS;
                } else if (tank.getFluidAmount() >= LN2_MB) {
                    tank.drain(LN2_MB, IFluidHandler.FluidAction.EXECUTE);
                    burnTicks = LN2_TICKS;
                }
            } else {
                burnTicks--;
            }
        }
        boolean active = !powered && burnTicks > 0;
        BlockState state = getBlockState();
        if (state.getValue(CryoDiffuserBlock.LIT) != active)
            level.setBlock(worldPosition, state.setValue(CryoDiffuserBlock.LIT, active), Block.UPDATE_ALL);

        if (!active || server.getGameTime() % EFFECT_INTERVAL != 0)
            return;

        // Freeze up to 2 exposed water source blocks per interval
        int frozen = 0;
        for (int i = 0; i < 6 && frozen < 2; i++) {
            int dx = server.random.nextInt(RADIUS * 2 + 1) - RADIUS;
            int dy = server.random.nextInt(3) - 1;
            int dz = server.random.nextInt(RADIUS * 2 + 1) - RADIUS;
            BlockPos p = worldPosition.offset(dx, dy, dz);
            if (!server.isLoaded(p))
                continue;
            if (server.getFluidState(p).getType() == Fluids.WATER && server.getFluidState(p).isSource()
                && server.getBlockState(p).is(Blocks.WATER)) {
                server.setBlock(p, Blocks.ICE.defaultBlockState(), Block.UPDATE_ALL);
                frozen++;
            }
        }

        // Cool & extinguish entities within RADIUS
        AABB box = new AABB(worldPosition).inflate(RADIUS);
        for (LivingEntity entity : server.getEntitiesOfClass(LivingEntity.class, box)) {
            if (SableCompat.distanceSqr(server, entity.position(), worldPosition.getCenter()) > RADIUS * RADIUS + 1)
                continue;
            if (entity.isOnFire())
                entity.clearFire();
            entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 20, entity.getTicksFrozen() + 15));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("DryIce", dryIceInv.serializeNBT(registries));
        tag.putInt("BurnTicks", burnTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        dryIceInv.deserializeNBT(registries, tag.getCompound("DryIce"));
        burnTicks = tag.getInt("BurnTicks");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String key = "createevenmorerecipes.fluids.cryo_diffuser.";
        tooltip.add(Component.literal("    ").append(Component.translatable(
            getBlockState().getValue(CryoDiffuserBlock.LIT) ? key + "cooling" : key + "idle")
            .withStyle(getBlockState().getValue(CryoDiffuserBlock.LIT) ? ChatFormatting.AQUA : ChatFormatting.GRAY)));
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    private final class FillOnlyTank implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return isLiquidNitrogen(stack);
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
