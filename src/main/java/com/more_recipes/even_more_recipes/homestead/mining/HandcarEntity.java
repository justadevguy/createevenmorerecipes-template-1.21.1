package com.more_recipes.even_more_recipes.homestead.mining;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rideable pump-action minecart that accelerates along rails when the rider presses forward.
 */
public class HandcarEntity extends AbstractMinecart {

    public HandcarEntity(EntityType<? extends HandcarEntity> type, Level level) {
        super(type, level);
    }

    public HandcarEntity(Level level, double x, double y, double z) {
        super(HomesteadMining.HANDCAR_ENTITY.get(), level, x, y, z);
    }

    @Override
    public Type getMinecartType() {
        return Type.RIDEABLE;
    }

    @Override
    protected Item getDropItem() {
        return HomesteadMining.HANDCAR.get();
    }

    @Override
    public ItemStack getPickResult() {
        return HomesteadMining.HANDCAR.toStack();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (isVehicle()) return InteractionResult.PASS;
        if (!level().isClientSide) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && getFirstPassenger() instanceof Player rider && rider.zza > 0) {
            Vec3 look = rider.getLookAngle();
            Vec3 motion = getDeltaMovement();
            double boost = 0.035;
            setDeltaMovement(motion.add(look.x * boost, 0, look.z * boost));
        }
    }
}
