package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Milker: milks Cows, Mooshrooms and Goats in reach into a {@value #CAPACITY} mB tank (Compressed 8x, Supercompressed 32x) of milk, pipes
 * drain it. Each adult gives {@value #PER_MILKING} mB every {@value #ANIMAL_COOLDOWN} ticks (its own cooldown kept in the
 * animal); one milking is one job. A full tank stops it. No item handler.
 */
public class MilkerBlockEntity extends CropAreaBlockEntity {

    @Override
    public boolean isAnimalMachine() {
        return true;
    }

    public static final int CAPACITY = 8000, PER_MILKING = 250, ANIMAL_COOLDOWN = 1200;
    private static final String KEY = "cemr_milked_until";

    private final FluidTank tank;
    private final IFluidHandler drainOnly;

    public MilkerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
        tank = new FluidTank(compressed ? tier.tanks(CAPACITY * 8) : CAPACITY, stack -> stack.getFluid() == NeoForgeMod.MILK.get()) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        drainOnly = OneTankFluidHandler.drainOnly(tank);
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return false;
    }

    @Override
    public IItemHandler handler() {
        return null;
    }

    @Override
    public IFluidHandler fluidHandler() {
        return drainOnly;
    }

    public FluidStack milk() {
        return tank.getFluid();
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        long now = server.getGameTime();
        int done = 0;
        for (Animal animal : entitiesInReach(server, radius, Animal.class)) {
            if (done >= actions || tank.getSpace() < PER_MILKING)
                break;
            if (!(animal instanceof Cow || animal instanceof Goat) || animal.isBaby() || !cooldownOver(animal, KEY, now, ANIMAL_COOLDOWN))
                continue;
            tank.fill(new FluidStack(NeoForgeMod.MILK.get(), PER_MILKING), IFluidHandler.FluidAction.EXECUTE);
            done++;
        }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.COW_MILK, SoundSource.BLOCKS, 0.5f, 1.0f);
    }

    @Override
    protected void extraGoggleLines(List<Component> tooltip) {
        tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.milk", tank.getFluidAmount(), tank.getCapacity()),
            tank.getSpace() < PER_MILKING ? ChatFormatting.GOLD : ChatFormatting.AQUA));
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        super.read(compound, registries, clientPacket);
    }
}
