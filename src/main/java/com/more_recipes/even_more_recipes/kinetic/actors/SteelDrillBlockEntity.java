package com.more_recipes.even_more_recipes.kinetic.actors;

import java.util.List;

import com.simibubi.create.content.kinetics.drill.DrillBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.BlockHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.createmod.catnip.math.VecHelper;

/**
 * A Steel Drill: breaks blocks {@link #SPEED_MULTIPLIER} times as fast as Create's drill, and mines with its
 * {@link DrillEnchantment} if it has one. The enchantment is saved (and synced, for the goggles) under
 * {@link DrillEnchantment#TAG}, and is also the block entity's implicit data component so it survives being
 * picked up and placed again.
 */
public class SteelDrillBlockEntity extends DrillBlockEntity {

    public static final float SPEED_MULTIPLIER = 3f;

    private DrillEnchantment enchantment;

    public SteelDrillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public DrillEnchantment getEnchantment() {
        return enchantment;
    }

    public void setEnchantment(DrillEnchantment enchantment) {
        this.enchantment = enchantment;
        setChanged();
    }

    @Override
    protected float getBreakSpeed() {
        return super.getBreakSpeed() * SPEED_MULTIPLIER;
    }

    @Override
    public void onBlockBroken(BlockState stateToBreak) {
        // Create's cobblestone generator shortcut drops plain block drops; a Silk Touch drill wants the real thing.
        boolean silk = enchantment != null && enchantment.kind() == DrillEnchantment.Kind.SILK_TOUCH;
        if (!silk && optimiseCobbleGen(stateToBreak))
            return;

        // BlockBreakingKineticBlockEntity.onBlockBroken, with the drill's tool in the loot context.
        Vec3 vec = VecHelper.offsetRandomly(VecHelper.getCenterOf(breakingPos), level.random, .125f);
        ItemStack tool = DrillEnchantment.toolFor(enchantment, level.registryAccess());
        BlockHelper.destroyBlockAs(level, breakingPos, null, tool, 1f, stack -> {
            if (stack.isEmpty())
                return;
            if (!level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS))
                return;
            if (level.restoringBlockSnapshots)
                return;

            ItemEntity itementity = new ItemEntity(level, vec.x, vec.y, vec.z, stack);
            itementity.setDefaultPickUpDelay();
            itementity.setDeltaMovement(Vec3.ZERO);
            level.addFreshEntity(itementity);
        });
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (enchantment != null)
            compound.put(DrillEnchantment.TAG, enchantment.toTag());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        enchantment = DrillEnchantment.fromNbt(compound);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        DrillEnchantment fromItem = input.get(SteelActors.DRILL_ENCHANTMENT);
        if (fromItem != null) {
            enchantment = fromItem;
            // The item's data arrives after the block was placed: tell the clients (the goggles show it).
            if (level != null && !level.isClientSide)
                notifyUpdate();
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (enchantment != null)
            components.set(SteelActors.DRILL_ENCHANTMENT, enchantment);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(DrillEnchantment.TAG);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (enchantment == null)
            return added;
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.builder().add(enchantment.displayName().copy().withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
