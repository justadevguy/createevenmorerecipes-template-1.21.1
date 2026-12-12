package com.more_recipes.even_more_recipes.mixin;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.belt.BeltTierContext;
import com.more_recipes.even_more_recipes.transport.belt.TieredBelt;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The metal belts: Create's belt block with a tier stored on its block entity (Create tests {@code AllBlocks.BELT.has} in about twenty
 * places, so a separate block would break most of its belt code). The tier multiplies the belt speed (capped, see below),
 * is saved to NBT, and tints the belt like a dye.
 */
@Mixin(BeltBlockEntity.class)
public abstract class BeltBlockEntityMixin implements TieredBelt {

    /** An item must not cross more than one belt segment per tick, or it would skip funnels and tunnels. */
    @Unique
    private static final float MAX_ITEM_MOVEMENT = 0.95f;

    @Shadow
    public Optional<DyeColor> color;

    @Unique
    private int createevenmorerecipes$tier = -1;

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$initTier(BlockEntityType<?> type, BlockPos pos, BlockState state, CallbackInfo ci) {
        TransportTier pending = BeltTierContext.pending();
        if (pending != null)
            createevenmorerecipes$setTier(pending);
    }

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$writeTier(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket,
                                                 CallbackInfo ci) {
        if (createevenmorerecipes$tier >= 0)
            compound.putInt("TransportTier", createevenmorerecipes$tier);
    }

    @Inject(method = "read", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$readTier(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket,
                                                CallbackInfo ci) {
        createevenmorerecipes$tier = compound.contains("TransportTier") ? compound.getInt("TransportTier") : -1;
    }

    @ModifyReturnValue(method = "getBeltMovementSpeed", at = @At("RETURN"), remap = false)
    private float createevenmorerecipes$tierSpeed(float speed) {
        TransportTier tier = createevenmorerecipes$getTier();
        if (tier == null)
            return speed;
        float scaled = speed * tier.beltSpeed;
        return Math.max(-MAX_ITEM_MOVEMENT, Math.min(MAX_ITEM_MOVEMENT, scaled));
    }

    @Override
    @Nullable
    public TransportTier createevenmorerecipes$getTier() {
        TransportTier[] all = TransportTier.values();
        return createevenmorerecipes$tier >= 0 && createevenmorerecipes$tier < all.length ? all[createevenmorerecipes$tier] : null;
    }

    @Override
    public void createevenmorerecipes$setTier(@Nullable TransportTier tier) {
        createevenmorerecipes$tier = tier == null ? -1 : tier.ordinal();
        if (tier != null)
            color = Optional.of(tier.beltDye());
    }
}
