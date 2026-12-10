package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Cane Cutter: cuts Sugar Cane, Bamboo and Cactus above the base block of each column (the base stays, so the plant
 * regrows) and keeps the drops in its nine-slot output buffer. Each block cut is one job; columns are cut from the top
 * down, and a block is skipped when its drops would not fit. Item capability: extract only.
 */
public class CaneCutterBlockEntity extends CropAreaBlockEntity {

    private static final ItemStack TOOL = new ItemStack(Items.IRON_AXE);
    private final IItemHandler outside = restricted(inventory, false, true);

    public CaneCutterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return true;
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    private static boolean isStalk(BlockState state) {
        return state.is(net.minecraft.world.level.block.Blocks.SUGAR_CANE) || state.is(net.minecraft.world.level.block.Blocks.CACTUS)
            || state.is(net.minecraft.world.level.block.Blocks.BAMBOO);
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dx = -radius; dx <= radius && done < actions; dx++)
            for (int dz = -radius; dz <= radius && done < actions; dz++) {
                // The tallest stalk of the column, found from the top of the reach down.
                for (int dy = 6; dy >= -DEPTH && done < actions; dy--) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos))
                        break;
                    BlockState state = server.getBlockState(pos);
                    if (!isStalk(state) || !server.getBlockState(pos.below()).is(state.getBlock()))
                        continue; // not a stalk, or the base block: leave it
                    if (!cut(server, pos.immutable(), state))
                        break;
                    done++;
                }
            }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.GRASS_BREAK, SoundSource.BLOCKS, 0.5f, 1.2f);
    }

    private boolean cut(ServerLevel server, BlockPos pos, BlockState state) {
        List<ItemStack> drops = state.getDrops(new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.TOOL, TOOL)
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null));
        // Everything must fit: simulate into a copy of the buffer.
        net.neoforged.neoforge.items.ItemStackHandler copy = new net.neoforged.neoforge.items.ItemStackHandler(SLOTS);
        for (int i = 0; i < SLOTS; i++)
            copy.setStackInSlot(i, inventory.getStackInSlot(i).copy());
        for (ItemStack drop : drops)
            if (!ItemHandlerHelper.insertItemStacked(copy, drop.copy(), false).isEmpty())
                return false;
        for (ItemStack drop : drops)
            ItemHandlerHelper.insertItemStacked(inventory, drop, false);
        server.removeBlock(pos, false);
        return true;
    }
}
