package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.more_recipes.even_more_recipes.transport.Transport;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.belt.TieredBelt;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.belt.BeltBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;

/** A metal belt drops, and is picked as, the matching tier of Belt Connector. */
@Mixin(BeltBlock.class)
public abstract class BeltBlockMixin {

    @ModifyReturnValue(method = "getDrops", at = @At("RETURN"), remap = false)
    private List<ItemStack> createevenmorerecipes$tierDrops(List<ItemStack> drops, BlockState state, LootParams.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof TieredBelt belt && belt.createevenmorerecipes$getTier() != null) {
            TransportTier tier = belt.createevenmorerecipes$getTier();
            for (int i = 0; i < drops.size(); i++)
                if (AllItems.BELT_CONNECTOR.isIn(drops.get(i)))
                    drops.set(i, new ItemStack(Transport.BELT_CONNECTORS.get(tier).get(), drops.get(i).getCount()));
        }
        return drops;
    }

    @ModifyReturnValue(method = "getCloneItemStack", at = @At("RETURN"), remap = false)
    private ItemStack createevenmorerecipes$tierClone(ItemStack original, BlockState state, HitResult target, LevelReader level,
                                                      BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof TieredBelt belt && belt.createevenmorerecipes$getTier() != null)
            return new ItemStack(Transport.BELT_CONNECTORS.get(belt.createevenmorerecipes$getTier()).get());
        return original;
    }
}
