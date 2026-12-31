package com.more_recipes.even_more_recipes.fluids.power;

import com.more_recipes.even_more_recipes.infrastructure.storage.SteelDrumBlockEntity;
import com.more_recipes.even_more_recipes.infrastructure.storage.SteelDrumItem;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** Fills Jerrycans, Steel Drums and buckets from its tank, one container at a time. */
public class DrumFillerBlockEntity extends KineticDevice {

    private final FluidTank tank;
    private final ItemStackHandler containers;
    private final ItemStackHandler filled;

    /** A filled container and what it took from the tank. */
    private record Fill(ItemStack result, int taken, int slot) {}

    public DrumFillerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = parts.input("fluid", 8000, fluid -> true);
        containers = parts.inputSlots("containers", 4, stack -> stack.getItem() instanceof SteelDrumItem
            || FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent());
        filled = parts.outputSlots("filled", 4);
        parts.cycle(20).perRpm(32).when(() -> next() != null)
            .room(() -> {
                Fill fill = next();
                return fill != null && store(fill.result(), true);
            })
            .then(() -> {
                Fill fill = next();
                if (fill == null || !store(fill.result(), true))
                    return;
                containers.extractItem(fill.slot(), 1, false);
                tank.drain(fill.taken(), FluidAction.EXECUTE);
                store(fill.result(), false);
            });
    }

    private boolean store(ItemStack stack, boolean simulate) {
        ItemStack left = stack;
        for (int i = 0; i < filled.getSlots() && !left.isEmpty(); i++)
            left = filled.insertItem(i, left, simulate);
        return left.isEmpty();
    }

    /** The first container that the tank can fill right up. */
    private @Nullable Fill next() {
        if (tank.isEmpty())
            return null;
        for (int slot = 0; slot < containers.getSlots(); slot++) {
            ItemStack stack = containers.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemStack one = stack.copyWithCount(1);
            if (one.getItem() instanceof SteelDrumItem) {
                SimpleFluidContent held = one.getOrDefault(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY);
                FluidStack now = held.copy();
                int space = SteelDrumBlockEntity.CAPACITY - now.getAmount();
                if (space <= 0 || tank.getFluidAmount() < space
                    || !now.isEmpty() && !FluidStack.isSameFluidSameComponents(now, tank.getFluid()))
                    continue;
                one.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(
                    tank.getFluid().copyWithAmount(SteelDrumBlockEntity.CAPACITY)));
                return new Fill(one, space, slot);
            }
            var handler = FluidUtil.getFluidHandler(one).orElse(null);
            if (handler == null)
                continue;
            int taken = handler.fill(tank.getFluid().copy(), FluidAction.EXECUTE);
            // only a full container leaves the line
            if (taken > 0 && handler.fill(tank.getFluid().copyWithAmount(1000), FluidAction.SIMULATE) == 0)
                return new Fill(handler.getContainer(), taken, slot);
        }
        return null;
    }
}
