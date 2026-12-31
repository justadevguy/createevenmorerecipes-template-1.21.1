package com.more_recipes.even_more_recipes.gasworks.spray;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids2.painter.PaintTargets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Two 4000 mB fill-only tanks: paint and propellant (Propane or Butane). */
public class AerosolCannerBlockEntity extends BlockEntity {

    static final int PAINT_PER_CAN = 250;
    static final int PROPELLANT_PER_CAN = 100;

    private final FluidTank paint = tank(s -> PaintTargets.kindOf(s.getFluid()) != null);
    private final FluidTank gas = tank(s -> s.getFluid() == ExpansionFluids.PROPANE.source().get()
        || s.getFluid() == ExpansionFluids.BUTANE.source().get());

    private final IFluidHandler handler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int i) {
            return (i == 0 ? paint : gas).getFluid();
        }

        @Override
        public int getTankCapacity(int i) {
            return 4000;
        }

        @Override
        public boolean isFluidValid(int i, FluidStack stack) {
            return (i == 0 ? paint : gas).isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return (paint.isFluidValid(stack) ? paint : gas).fill(stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };

    public AerosolCannerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private FluidTank tank(java.util.function.Predicate<FluidStack> valid) {
        return new FluidTank(4000, valid) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
    }

    public IFluidHandler handler() {
        return handler;
    }

    /** Refills an empty Spray Can with one can of the held paint. */
    void fill(ItemStack can) {
        if (!SprayCanItem.isEmptyCan(can) || paint.getFluidAmount() < PAINT_PER_CAN
            || gas.getFluidAmount() < PROPELLANT_PER_CAN)
            return;
        SprayCanItem.load(can, paint.drain(PAINT_PER_CAN, IFluidHandler.FluidAction.EXECUTE));
        gas.drain(PROPELLANT_PER_CAN, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Paint", paint.writeToNBT(registries, new CompoundTag()));
        tag.put("Gas", gas.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        paint.readFromNBT(registries, tag.getCompound("Paint"));
        gas.readFromNBT(registries, tag.getCompound("Gas"));
    }
}
