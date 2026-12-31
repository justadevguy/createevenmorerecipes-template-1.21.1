package com.more_recipes.even_more_recipes.pyro.weapons;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * One fuel slot (Soot, coal or charcoal). Every {@link #INTERVAL} ticks, with a redstone signal, it puffs: everything within
 * {@link #RADIUS} is blinded and mobs there lose their target. One Soot lasts {@link #SOOT_TICKS}, coal or charcoal {@link #COAL_TICKS}.
 */
public class SmokeScreenBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    public static final int RADIUS = 5;
    public static final int SOOT_TICKS = 200;
    public static final int COAL_TICKS = 800;
    private static final int BLIND_TICKS = 60;

    private int smoke;

    public final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return smokeTicks(stack) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            sync();
        }
    };

    /** Hoppers and funnels may fill the slot, never empty it. */
    public final IItemHandler automation = new InsertOnlyItemHandler(items);

    public SmokeScreenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static int smokeTicks(ItemStack stack) {
        if (stack.is(Pyro.SOOT.get()))
            return SOOT_TICKS;
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL) ? COAL_TICKS : 0;
    }

    public void puff(ServerLevel level) {
        if (!level.hasNeighborSignal(worldPosition))
            return;
        if (smoke <= 0) {
            ItemStack fuel = items.getStackInSlot(0);
            smoke = smokeTicks(fuel);
            if (smoke == 0)
                return;
            items.extractItem(0, 1, false);
        }
        smoke -= INTERVAL;
        setChanged();
        BlockPos p = worldPosition;
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 30, RADIUS * 0.5, 0.8,
            RADIUS * 0.5, 0.005);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 1.0, p.getZ() + 0.5, 40, RADIUS * 0.5, 0.8, RADIUS * 0.5, 0.01);
        Vec3 centre = SableCompat.toGlobal(level, p, Vec3.atCenterOf(p));
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(RADIUS))) {
            if (living.distanceToSqr(centre) > RADIUS * RADIUS || living.isSpectator())
                continue;
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLIND_TICKS, 0, false, false, true));
            if (living instanceof Mob mob)
                mob.setTarget(null);
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "smoke_screen");
        PyroGoggles.value(tooltip, "fuel", items.getStackInSlot(0).getCount(), ChatFormatting.GOLD);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Fuel", items.serializeNBT(registries));
        tag.putInt("Smoke", smoke);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("Fuel"));
        smoke = tag.getInt("Smoke");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
