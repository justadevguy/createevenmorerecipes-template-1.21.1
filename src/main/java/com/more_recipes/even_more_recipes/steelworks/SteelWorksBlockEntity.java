package com.more_recipes.even_more_recipes.steelworks;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/**
 * Shared BlockEntity for Steel Works machines, traps, and fluid vessels.
 */
public class SteelWorksBlockEntity extends BlockEntity {
    public final FluidTank tank = new FluidTank(16000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    public final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int tickCounter = 0;

    public SteelWorksBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        tickCounter++;
        if (tickCounter % 20 != 0) return;

        BlockState state = getBlockState();
        if (state.is(SteelWorks.FIRE_SUPPRESSION_SPRINKLER.get())) {
            extinguishNearbyFires(serverLevel);
        } else if (state.is(SteelWorks.CHLORINE_GAS_TRAP.get()) && serverLevel.hasNeighborSignal(worldPosition)) {
            applyTrapEffect(serverLevel, new MobEffectInstance(MobEffects.POISON, 80, 1), true);
        } else if (state.is(SteelWorks.CRYO_FREEZER_TRAP.get()) && serverLevel.hasNeighborSignal(worldPosition)) {
            applyTrapEffect(serverLevel, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3), false);
        } else if (state.is(SteelWorks.FOAM_CANNON.get()) && serverLevel.hasNeighborSignal(worldPosition)) {
            applyTrapEffect(serverLevel, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), false);
        }
    }

    private void extinguishNearbyFires(ServerLevel serverLevel) {
        BlockPos.betweenClosedStream(worldPosition.offset(-4, -2, -4), worldPosition.offset(4, 2, 4))
                .forEach(p -> {
                    if (serverLevel.getBlockState(p).is(Blocks.FIRE)) {
                        serverLevel.removeBlock(p, false);
                    }
                });
    }

    private void applyTrapEffect(ServerLevel serverLevel, MobEffectInstance effect, boolean toxic) {
        Vec3 center = Vec3.atCenterOf(worldPosition);
        AABB box = new AABB(center, center).inflate(3.5);
        List<LivingEntity> entities = serverLevel.getEntitiesOfClass(LivingEntity.class, box);
        for (LivingEntity entity : entities) {
            if (SableCompat.distanceSqr(serverLevel, center, entity.position()) > 12.25) continue;
            entity.addEffect(new MobEffectInstance(effect));
            if (toxic) {
                entity.hurt(serverLevel.damageSources().magic(), 2.0f);
            } else {
                entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze() + 40, 200));
            }
        }
        serverLevel.sendParticles(
                toxic ? ParticleTypes.SNEEZE : ParticleTypes.SNOWFLAKE,
                center.x, center.y + 0.5, center.z, 6, 1.2, 0.4, 1.2, 0.02
        );
    }

    public void onRightClick(Player player) {
        int mb = tank.getFluidAmount();
        int cap = tank.getCapacity();
        player.displayClientMessage(
                Component.literal(getBlockState().getBlock().getName().getString() + ": " + mb + " / " + cap + " mB"),
                true
        );
    }

    public int getComparatorOutput() {
        if (tank.getCapacity() <= 0) return 0;
        return Math.round(15.0f * tank.getFluidAmount() / tank.getCapacity());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tank.writeToNBT(registries, tag);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
