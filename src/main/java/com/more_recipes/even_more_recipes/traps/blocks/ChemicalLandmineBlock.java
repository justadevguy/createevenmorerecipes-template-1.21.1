package com.more_recipes.even_more_recipes.traps.blocks;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.traps.TrapTier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Chemical / Fluid Landmine: holds 1000 mB of fluid (Acid, Naphtha, Coolant, Molten Metal, etc.)
 * and releases a lingering area-denial cloud on detonation.
 */
public class ChemicalLandmineBlock extends LandmineBlock {

    public ChemicalLandmineBlock(TrapTier tier, Properties properties) {
        super(tier, false, properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChemicalLandmineBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected void detonate(ServerLevel level, BlockPos pos, BlockState state) {
        FluidStack payload = FluidStack.EMPTY;
        if (level.getBlockEntity(pos) instanceof ChemicalLandmineBlockEntity be) {
            payload = be.tank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
        }
        super.detonate(level, pos, state);

        if (!payload.isEmpty()) {
            spawnFluidCloud(level, pos, payload);
        }
    }

    public static void spawnFluidCloud(ServerLevel level, BlockPos pos, FluidStack fluid) {
        String id = BuiltInRegistries.FLUID.getKey(fluid.getFluid()).getPath();
        AreaEffectCloud cloud = new AreaEffectCloud(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5);
        cloud.setRadius(3.5f);
        cloud.setRadiusOnUse(-0.25f);
        cloud.setWaitTime(5);
        cloud.setDuration(160);

        if (id.contains("acid") || id.contains("chlorine")) {
            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            cloud.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0));
        } else if (id.contains("coolant") || id.contains("nitrogen") || id.contains("cryo")) {
            cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 2));
        } else if (id.contains("naphtha") || id.contains("lava") || id.contains("molten") || id.contains("oil")) {
            cloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
            level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    2.0f, true, Level.ExplosionInteraction.NONE);
        } else {
            cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
        }
        level.addFreshEntity(cloud);
    }
}
