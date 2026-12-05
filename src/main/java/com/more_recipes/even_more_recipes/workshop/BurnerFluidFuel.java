package com.more_recipes.even_more_recipes.workshop;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.mixin.BlazeBurnerFuelAccessor;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Liquid fuel for Create's Blaze Burner: pipes (and anything else that fills through the fluid capability, such as a
 * Portable Fluid Interface or a hose) feed the fuels registered here straight into its burn time.
 * <p>
 * Liquid fuel is always <b>regular</b> fuel (Kindled heat, never Superheated). It is refused while the burner runs on
 * special fuel (a Blaze Cake), and in creative burners. It tops the burn time up to Create's cap,
 * {@link BlazeBurnerBlockEntity#MAX_HEAT_CAPACITY} (10000 ticks), as Create's own overflow insertion of solid fuel does,
 * so a pipe accepts only what still fits; amounts convert at the fuel's ticks per mB (any amount, not only whole
 * units). Only Create's {@code AllBlockEntityTypes.HEATER} gets the capability: the Extreme Blaze Burner (its own type)
 * would read regular fuel as Superheated.
 * <p>
 * Register a fuel from a sub-holder's {@code commonSetup}: {@code BurnerFluidFuel.register(fluid::get, 100, 400)}.
 */
public final class BurnerFluidFuel {

    /** {@code amount} mB burn for {@code burnTicks} ticks. */
    public record Fuel(int amount, int burnTicks) {}

    private static final Map<Supplier<? extends Fluid>, Fuel> FUELS = new LinkedHashMap<>();

    private BurnerFluidFuel() {}

    /** Adds a liquid fuel: {@code amount} mB keeps a burner Kindled for {@code burnTicks} ticks. */
    public static synchronized void register(Supplier<? extends Fluid> fluid, int amount, int burnTicks) {
        if (amount <= 0 || burnTicks <= 0)
            throw new IllegalArgumentException("Bad burner fuel");
        FUELS.put(fluid, new Fuel(amount, burnTicks));
    }

    /** The fuel entry for this fluid, or null. */
    public static @Nullable Fuel fuelFor(FluidStack stack) {
        if (stack.isEmpty())
            return null;
        for (Map.Entry<Supplier<? extends Fluid>, Fuel> entry : FUELS.entrySet())
            if (stack.is(entry.getKey().get()))
                return entry.getValue();
        return null;
    }

    /** Every registered fuel (JEI info). */
    public static Map<Supplier<? extends Fluid>, Fuel> all() {
        return FUELS;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, AllBlockEntityTypes.HEATER.get(),
            (burner, side) -> new Handler(burner));
    }

    /** A fill-only, contentless tank on the burner. */
    private record Handler(BlazeBurnerBlockEntity burner) implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return 1000;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return fuelFor(stack) != null;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            Fuel fuel = fuelFor(resource);
            if (fuel == null || burner.isCreative())
                return 0;
            FuelType active = burner.getActiveFuel();
            if (active == FuelType.SPECIAL)
                return 0;
            int remaining = active == FuelType.NONE ? 0 : burner.getRemainingBurnTime();
            int room = BlazeBurnerBlockEntity.MAX_HEAT_CAPACITY - remaining;
            if (room <= 0)
                return 0;
            int amount = (int) Math.min(resource.getAmount(), (long) room * fuel.amount() / fuel.burnTicks());
            int ticks = (int) ((long) amount * fuel.burnTicks() / fuel.amount());
            if (amount <= 0 || ticks <= 0)
                return 0;
            if (action.execute()) {
                BlazeBurnerFuelAccessor accessor = (BlazeBurnerFuelAccessor) burner;
                accessor.createevenmorerecipes$setActiveFuel(FuelType.NORMAL);
                accessor.createevenmorerecipes$setRemainingBurnTime(remaining + ticks);
                burner.updateBlockState();
                burner.setChanged();
            }
            return amount;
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
