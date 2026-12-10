package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Tree Planter: plants Saplings from its nine-slot store on free spots of its area, one tree per 3 x 3 so crowns have
 * room: a spot is skipped when a Sapling or log stands within one block of it. Only spots whose Sapling {@code canSurvive}
 * (dirt-like ground, light) are used. Item capability: insert only (saplings).
 */
public class TreePlanterBlockEntity extends CropAreaBlockEntity {

    private final IItemHandler outside = restricted(inventory, true, false);

    public TreePlanterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    private static Block saplingOf(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof SaplingBlock ? item.getBlock() : null;
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return saplingOf(stack) != null;
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dy = 0; dy >= -DEPTH && done < actions; dy--)
            for (int dx = -radius; dx <= radius && done < actions; dx++)
                for (int dz = -radius; dz <= radius && done < actions; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos) || !server.getBlockState(pos).isAir() || crowded(server, pos))
                        continue;
                    if (plantAt(server, pos.immutable()))
                        done++;
                    else if (!hasSaplings())
                        return;
                }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.6f, 1.0f);
    }

    /** A Sapling or log within one block (same layer, one above, one below). */
    private static boolean crowded(ServerLevel server, BlockPos pos) {
        BlockPos.MutableBlockPos near = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++)
            for (int y = -1; y <= 1; y++)
                for (int z = -1; z <= 1; z++) {
                    near.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                    BlockState state = server.getBlockState(near);
                    if (state.is(BlockTags.SAPLINGS) || state.is(BlockTags.LOGS))
                        return true;
                }
        return false;
    }

    private boolean hasSaplings() {
        for (int i = 0; i < inventory.getSlots(); i++)
            if (!inventory.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    private boolean plantAt(ServerLevel server, BlockPos pos) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            Block sapling = saplingOf(inventory.getStackInSlot(slot));
            if (sapling == null || !sapling.defaultBlockState().canSurvive(server, pos))
                continue;
            server.setBlock(pos, sapling.defaultBlockState(), 3);
            inventory.extractItem(slot, 1, false);
            return true;
        }
        return false;
    }

    @Override
    protected void extraGoggleLines(List<Component> tooltip) {
        int saplings = 0;
        for (int i = 0; i < inventory.getSlots(); i++)
            saplings += inventory.getStackInSlot(i).getCount();
        tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.saplings", saplings),
            saplings > 0 ? ChatFormatting.AQUA : ChatFormatting.RED));
    }
}
