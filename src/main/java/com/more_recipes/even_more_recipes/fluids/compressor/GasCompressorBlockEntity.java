package com.more_recipes.even_more_recipes.fluids.compressor;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinders;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * The Gas Compressor: input slot 0 is the cylinder slot (Gas Cylinders only; a full one may be taken out by
 * automation), an 8000 mB input tank (any gas, or a fluid a recipe takes), one 4000 mB drain-only output tank and one
 * item output slot. {@code gas_compressing} recipes compress a gas into a liquid or an item. Built-in: while turning,
 * a cylinder in the slot is filled from the input tank with any gas, {@value #FILL_PER_TICK} mB per tick at 16 RPM.
 * Compressed tier ({@code compressed_gas_compressor}): {@code COMPRESSED_LAYOUT}, 2x speed (also the cylinder fill), 8x stress.
 */
public class GasCompressorBlockEntity extends WorkshopMachineBlockEntity<GasCompressingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final int FILL_PER_TICK = 50;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 1).withInputTank(8000).withOutputTanks(1, 4000);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public GasCompressorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, false);
    }

    public GasCompressorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return GasCompressors.COMPRESSING;
    }

    @Override
    protected int inputSlotLimit(int slot) {
        return 1;
    }

    /** Gas Cylinders that are not full yet (a full one can be taken out). */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (!stack.is(GasCylinders.TAG))
            return false;
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        return handler == null || handler.getFluidInTank(0).getAmount() < handler.getTankCapacity(0);
    }

    /** Any gas (it can fill cylinders) or a fluid a recipe takes. */
    @Override
    protected boolean acceptsFluid(FluidStack stack) {
        return !stack.isEmpty() && (FluidHazards.isGas(stack) || super.acceptsFluid(stack));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || inputTank == null || inputTank.isEmpty())
            return;
        if (level.getGameTime() % 4 != 0)
            return;
        ItemStack cylinder = inputInv.getStackInSlot(0);
        if (cylinder.isEmpty() || !cylinder.is(GasCylinders.TAG))
            return;
        float speed = workingSpeed();
        if (speed == 0 || speed < effectiveRequiredRpm())
            return;
        IFluidHandlerItem handler = cylinder.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null)
            return;
        int want = Math.max(1, Math.round(FILL_PER_TICK * 4 * speed / REFERENCE_RPM * speedMultiplier()));
        FluidStack offer = inputTank.drain(want, IFluidHandler.FluidAction.SIMULATE);
        if (offer.isEmpty())
            return;
        int taken = handler.fill(offer, IFluidHandler.FluidAction.EXECUTE);
        if (taken > 0) {
            inputTank.drain(taken, IFluidHandler.FluidAction.EXECUTE);
            ItemStack updated = handler.getContainer();
            if (updated != cylinder)
                inputInv.setStackInSlot(0, updated);
            markDirty();
        }
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(8) != 0)
            return;
        level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
            worldPosition.getZ() + 0.5, 0, 0.03, 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack cylinder = inputInv.getStackInSlot(0);
        if (!cylinder.isEmpty()) {
            IFluidHandlerItem handler = cylinder.getCapability(Capabilities.FluidHandler.ITEM);
            if (handler != null) {
                FluidStack held = handler.getFluidInTank(0);
                tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.gas_compressor.cylinder",
                    held.isEmpty() ? Component.translatable("createevenmorerecipes.gas_compressor.cylinder.empty") : held.getHoverName(),
                    String.format("%,d", held.getAmount()), String.format("%,d", handler.getTankCapacity(0))))
                    .withStyle(ChatFormatting.AQUA));
            }
        }
        return true;
    }
}
