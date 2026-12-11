package com.more_recipes.even_more_recipes.homestead.traversal;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Pushable/rideable 18-slot early mobile chest that gets a speed boost on dirt paths and cobblestone.
 */
public class WheelbarrowEntity extends Entity {

    private final ItemStackHandler inv = new ItemStackHandler(18);

    public WheelbarrowEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Items")) inv.deserializeNBT(registryAccess(), tag.getCompound("Items"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("Items", inv.serializeNBT(registryAccess()));
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && !level().isClientSide) {
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty()) {
                for (int i = inv.getSlots() - 1; i >= 0; i--) {
                    ItemStack s = inv.extractItem(i, 64, false);
                    if (!s.isEmpty()) {
                        player.getInventory().placeItemBackInInventory(s);
                        break;
                    }
                }
            } else {
                ItemStack rem = held.copy();
                for (int i = 0; i < inv.getSlots(); i++) {
                    rem = inv.insertItem(i, rem, false);
                    if (rem.isEmpty()) break;
                }
                if (!player.isCreative()) player.setItemInHand(hand, rem);
            }
            return InteractionResult.SUCCESS;
        }
        if (!level().isClientSide && !isVehicle()) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isRemoved()) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty()) Containers.dropItemStack(level(), getX(), getY(), getZ(), s);
            }
            spawnAtLocation(HomesteadTraversal.WHEELBARROW.get());
            discard();
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!isNoGravity()) {
            setDeltaMovement(getDeltaMovement().add(0, -0.04, 0));
        }
        if (getFirstPassenger() instanceof Player rider && rider.zza != 0) {
            BlockPos under = blockPosition().below();
            BlockState below = level().getBlockState(under);
            double speed = (below.is(Blocks.DIRT_PATH) || below.is(Blocks.COBBLESTONE)) ? 0.28 : 0.19;
            Vec3 look = rider.getLookAngle();
            Vec3 horiz = new Vec3(look.x, 0, look.z).normalize().scale(speed * Math.signum(rider.zza));
            setDeltaMovement(horiz.x, getDeltaMovement().y, horiz.z);
            setYRot(rider.getYRot());
        } else {
            setDeltaMovement(getDeltaMovement().multiply(0.75, 1.0, 0.75));
        }
        move(MoverType.SELF, getDeltaMovement());
    }
}
