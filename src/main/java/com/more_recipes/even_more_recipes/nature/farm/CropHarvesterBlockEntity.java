package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Crop Harvester: cuts every fully grown crop in its area (wheat and other {@code CropBlock}s, Nether Wart, Cocoa,
 * Sweet Berry Bushes, and the Melon and Pumpkin blocks) and puts the drops in its nine-slot output buffer; funnels, chutes,
 * belts and arms take items out. A crop that drops its own seed is replanted for one of those seeds (age 0); berries are
 * picked without breaking the bush. A crop is skipped when its drops would not fit, so a full buffer just stops it.
 * Cutting is done with an unenchanted Iron Hoe's loot (no Fortune).
 */
public class CropHarvesterBlockEntity extends CropAreaBlockEntity {

    private static final ItemStack TOOL = new ItemStack(Items.IRON_HOE);
    private final IItemHandler outside = restricted(inventory, false, true);

    public CropHarvesterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return true; // only the harvester itself inserts, through the inventory directly
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    /** Whether the block is a crop this machine harvests, ready to cut. */
    public static boolean isRipe(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop)
            return crop.isMaxAge(state);
        if (block instanceof NetherWartBlock)
            return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
        if (block instanceof CocoaBlock)
            return state.getValue(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE;
        if (block instanceof SweetBerryBushBlock)
            return state.getValue(SweetBerryBushBlock.AGE) >= SweetBerryBushBlock.MAX_AGE;
        return state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN);
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dy = 0; dy >= -DEPTH && done < actions; dy--)
            for (int dx = -radius; dx <= radius && done < actions; dx++)
                for (int dz = -radius; dz <= radius && done < actions; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos))
                        continue;
                    BlockState state = server.getBlockState(pos);
                    if (isRipe(state) && harvest(server, pos.immutable(), state))
                        done++;
                }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 0.5f, 0.9f);
    }

    /** Cuts one crop; false (and the crop left alone) when the drops would not fit. */
    private boolean harvest(ServerLevel server, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        boolean berries = block instanceof SweetBerryBushBlock;
        List<ItemStack> drops = state.getDrops(new LootParams.Builder(server)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.TOOL, TOOL)
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, null));
        boolean replant = false;
        if (block instanceof CropBlock || block instanceof NetherWartBlock || block instanceof CocoaBlock) {
            ItemStack seed = block.getCloneItemStack(server, pos, state);
            for (ItemStack drop : drops)
                if (!replant && ItemStack.isSameItem(drop, seed) && !drop.isEmpty()) {
                    drop.shrink(1);
                    replant = true;
                }
        }
        int vigor = com.more_recipes.even_more_recipes.nature.genetics.Genetics.vigorAt(server, pos);
        if (vigor > 0)
            com.more_recipes.even_more_recipes.nature.genetics.Genetics.boost(drops, vigor, block.getCloneItemStack(server, pos, state).getItem(),
                server.random);
        if (!canStore(drops))
            return false;
        for (ItemStack drop : drops)
            store(drop);
        if (berries)
            server.setBlock(pos, state.setValue(SweetBerryBushBlock.AGE, 1), 2);
        else if (replant) {
            BlockState fresh = block.defaultBlockState();
            if (state.hasProperty(CocoaBlock.FACING))
                fresh = fresh.setValue(CocoaBlock.FACING, state.getValue(CocoaBlock.FACING));
            server.setBlock(pos, fresh, 3);
        }
        else {
            com.more_recipes.even_more_recipes.nature.genetics.Genetics.setVigorAt(server, pos, 0);
            server.removeBlock(pos, false);
        }
        return true;
    }

    private boolean canStore(List<ItemStack> drops) {
        // Simulate against copies of the slots: every drop must fit somewhere.
        ItemStack[] slots = new ItemStack[inventory.getSlots()];
        for (int i = 0; i < slots.length; i++)
            slots[i] = inventory.getStackInSlot(i).copy();
        for (ItemStack drop : drops) {
            ItemStack rest = drop.copy();
            for (int i = 0; i < slots.length && !rest.isEmpty(); i++) {
                ItemStack slot = slots[i];
                if (slot.isEmpty()) {
                    slots[i] = rest.copy();
                    rest = ItemStack.EMPTY;
                } else if (ItemStack.isSameItemSameComponents(slot, rest)) {
                    int room = Math.min(slot.getMaxStackSize(), inventory.getSlotLimit(i)) - slot.getCount();
                    int moved = Math.min(room, rest.getCount());
                    slot.grow(moved);
                    rest.shrink(moved);
                }
            }
            if (!rest.isEmpty())
                return false;
        }
        return true;
    }

    private void store(ItemStack stack) {
        ItemStack rest = ItemHandlerHelper.insertItemStacked(inventory, stack, false);
        if (!rest.isEmpty() && level != null)
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, rest);
    }
}
