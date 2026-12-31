package com.more_recipes.even_more_recipes.pyro.weapons;

import java.util.List;

import com.more_recipes.even_more_recipes.pyro.AshSource;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Fuel in ticks: each coal or charcoal adds {@link #TICKS_PER_FUEL}, up to {@link #MAX_FUEL_ITEMS} of them. */
public class EmberBedBlockEntity extends TrapOwnerBlockEntity implements AshSource, IHaveGoggleInformation {

    public static final int INTERVAL = 100;
    public static final int TICKS_PER_FUEL = 6000;
    public static final int MAX_FUEL_ITEMS = 8;

    private int fuel;
    private int burned;

    public EmberBedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isFuel(ItemStack stack) {
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
    }

    public int fuel() {
        return fuel;
    }

    public boolean addFuel() {
        if (fuel + TICKS_PER_FUEL > TICKS_PER_FUEL * MAX_FUEL_ITEMS)
            return false;
        fuel += TICKS_PER_FUEL;
        sync();
        return true;
    }

    /** Spends {@code ticks}; false when the bed has burnt out. */
    public boolean burn(int ticks) {
        int spent = Math.min(ticks, fuel);
        fuel -= spent;
        burned += spent;
        sync();
        return fuel > 0;
    }

    @Override
    public int takeBurnedTicks() {
        int taken = burned;
        burned = 0;
        return taken;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "ember_bed");
        PyroGoggles.value(tooltip, "burn_left", PyroGoggles.seconds(fuel), ChatFormatting.GOLD);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Fuel", fuel);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fuel = tag.getInt("Fuel");
    }
}
