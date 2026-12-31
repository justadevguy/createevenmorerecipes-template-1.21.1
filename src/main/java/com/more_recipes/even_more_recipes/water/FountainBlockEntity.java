package com.more_recipes.even_more_recipes.water;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.fluids3.Fluids3;
import com.more_recipes.even_more_recipes.util.device.SmartDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** 2000 mB of water to drink, 250 mB a sip; what it does depends on the water. */
public class FountainBlockEntity extends SmartDevice {
    private static final int SIP = 250;
    private final boolean cooler;
    private final FluidTank water;

    public FountainBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean cooler) {
        super(type, pos, state);
        this.cooler = cooler;
        water = parts().input("drinking_water", 2000, stack -> effects(stack.getFluid(), 1) != null);
    }

    /** True when the player drank. */
    public boolean drink(Player player) {
        if (water.getFluidAmount() < SIP)
            return false;
        int factor = cooler && ColdLevel.around(level, worldPosition).satisfies(ColdLevel.CHILLED) ? 2 : 1;
        List<MobEffectInstance> effects = effects(water.getFluid().getFluid(), factor);
        if (effects == null)
            return false;
        if (!level.isClientSide) {
            water.drain(SIP, IFluidHandler.FluidAction.EXECUTE);
            effects.forEach(player::addEffect);
            player.clearFire();
            level.playSound(null, worldPosition, SoundEvents.GENERIC_DRINK, SoundSource.BLOCKS, 0.7f, 1f);
        }
        return true;
    }

    /** The effects of a sip (empty for plain water); null for a fluid that nobody should drink. */
    private static List<MobEffectInstance> effects(Fluid fluid, int factor) {
        if (fluid.isSame(Fluids.WATER))
            return List.of();
        if (fluid.isSame(Fluids3.POTABLE_WATER.source().get()))
            return List.of(new MobEffectInstance(MobEffects.REGENERATION, 120 * factor));
        if (fluid.isSame(Fluids3.SOFT_WATER.source().get()))
            return List.of(new MobEffectInstance(MobEffects.ABSORPTION, 600 * factor));
        if (fluid.isSame(Fluids3.CHILLED_WATER.source().get()))
            return List.of(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400 * factor));
        if (fluid.isSame(Fluids2.MINERAL_WATER.source().get()))
            return List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600 * factor),
                new MobEffectInstance(MobEffects.DIG_SPEED, 600 * factor));
        return null;
    }
}
