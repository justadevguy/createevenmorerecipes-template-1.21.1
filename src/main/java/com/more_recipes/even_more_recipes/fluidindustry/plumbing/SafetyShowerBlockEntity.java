package com.more_recipes.even_more_recipes.fluidindustry.plumbing;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Every {@value #INTERVAL} ticks washes each living thing standing up to {@value #REACH} blocks below that is burning or
 * has a harmful effect: the fire goes out and the harmful effects (not the helpful ones) end. {@value #COST} mB of water
 * each.
 */
public class SafetyShowerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 10;
    public static final int REACH = 3;
    public static final int COST = 250;
    public static final int CAPACITY = 4000;

    public final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.is(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            sendData();
        }
    };

    public SafetyShowerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return OneTankFluidHandler.fillOnly(tank);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || tank.getFluidAmount() < COST
            || level.getGameTime() % INTERVAL != Math.floorMod(worldPosition.hashCode(), INTERVAL))
            return;
        // The column under the head, in the block's own frame; on a Sable sub-level the query is made around its
        // global position and each hit is moved back into that frame.
        AABB column = new AABB(worldPosition.getX(), worldPosition.getY() - REACH, worldPosition.getZ(),
            worldPosition.getX() + 1, worldPosition.getY(), worldPosition.getZ() + 1);
        Vec3 centre = SableCompat.toGlobal(level, worldPosition, column.getCenter());
        AABB search = AABB.ofSize(centre, REACH + 2, REACH + 2, REACH + 2);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, search, LivingEntity::isAlive)) {
            Vec3 local = SableCompat.toFrameOf(level, worldPosition, entity.getBoundingBox().getCenter());
            if (!column.inflate(0.25).contains(local) || !needsWash(entity))
                continue;
            entity.clearFire();
            for (MobEffectInstance effect : List.copyOf(entity.getActiveEffects()))
                if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                    entity.removeEffect(effect.getEffect());
            tank.drain(COST, IFluidHandler.FluidAction.EXECUTE);
            Vec3 at = entity.position();
            server.sendParticles(ParticleTypes.SPLASH, at.x, at.y + entity.getBbHeight(), at.z, 40, 0.3, 0.3, 0.3, 0.1);
            level.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.7f, 1f);
            if (tank.getFluidAmount() < COST)
                break;
        }
    }

    private static boolean needsWash(LivingEntity entity) {
        return entity.isOnFire() || entity.getActiveEffects().stream()
            .anyMatch(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PlumbingText.line(tooltip, getBlockState().getBlock().getName(), ChatFormatting.WHITE);
        PlumbingText.tank(tooltip, tank);
        return true;
    }
}
