package com.more_recipes.even_more_recipes.fluids.power;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.lubrication.LubricationFluids;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Motor Oil for the Combustion Engine beside it; half comes back as Spent Oil. */
public class EngineSumpBlockEntity extends SmartDevice {

    private final FluidTank oil;
    private final FluidTank spent;
    private int half;

    public EngineSumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        oil = parts.input("motor_oil", 4000, fluid -> fluid.is(ExpansionFluids.MOTOR_OIL.source().get()));
        spent = parts.output("spent_oil", 4000);
    }

    /** Has Motor Oil and room for what comes back. */
    public boolean ready() {
        return !oil.isEmpty() && spent.getSpace() > 0;
    }

    /** Uses up to {@code mb} of Motor Oil. */
    public void use(int mb) {
        int used = oil.drain(mb, FluidAction.EXECUTE).getAmount();
        half += used;
        if (half >= 2) {
            spent.fill(new FluidStack(LubricationFluids.SPENT_OIL.source().get(), half / 2), FluidAction.EXECUTE);
            half %= 2;
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Half", half);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        half = tag.getInt("Half");
    }
}
