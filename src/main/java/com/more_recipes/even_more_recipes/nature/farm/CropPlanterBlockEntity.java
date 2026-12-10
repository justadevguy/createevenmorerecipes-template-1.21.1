package com.more_recipes.even_more_recipes.nature.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.nature.Nature;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Crop Planter: takes seeds in its nine-slot store (funnels, chutes, belts and arms insert; nothing comes out) and
 * plants them on every free farmland spot in its area. Dirt, Grass Blocks, Coarse Dirt, Dirt Paths and Loam under an
 * empty spot are tilled into farmland first, but only when the held seed can grow there (a crop). It plants
 * {@code CropBlock}s, Stems (Melon, Pumpkin), Nether Wart (on Soul Sand) and Sweet Berry Bushes: anything whose block
 * survives on the spot, which the game decides.
 */
public class CropPlanterBlockEntity extends CropAreaBlockEntity {

    private final IItemHandler outside = restricted(inventory, true, false);

    public CropPlanterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed);
    }

    /** Whether an item is a seed this machine plants. */
    public static boolean isSeed(ItemStack stack) {
        return plantOf(stack) != null;
    }

    private static Block plantOf(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item))
            return null;
        Block block = item.getBlock();
        return block instanceof CropBlock || block instanceof StemBlock || block instanceof NetherWartBlock
            || block instanceof SweetBerryBushBlock ? block : null;
    }

    @Override
    protected boolean acceptsItem(ItemStack stack) {
        return isSeed(stack);
    }

    @Override
    public IItemHandler handler() {
        return outside;
    }

    private static boolean tillable(BlockState state) {
        return state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.COARSE_DIRT)
            || state.is(Blocks.DIRT_PATH) || state.is(Nature.LOAM.get());
    }

    @Override
    protected void pass(ServerLevel server, int radius, int actions) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int done = 0;
        for (int dy = 0; dy >= -DEPTH && done < actions; dy--)
            for (int dx = -radius; dx <= radius && done < actions; dx++)
                for (int dz = -radius; dz <= radius && done < actions; dz++) {
                    pos.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
                    if (!server.isLoaded(pos) || !server.getBlockState(pos).isAir())
                        continue;
                    if (plantAt(server, pos.immutable()))
                        done++;
                    else if (!hasSeeds())
                        return;
                }
        if (done > 0)
            server.playSound(null, worldPosition, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.5f, 1.0f);
    }

    private boolean hasSeeds() {
        for (int i = 0; i < inventory.getSlots(); i++)
            if (!inventory.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    /** Plants one seed at the empty spot {@code pos}; false if no stored seed can go there. */
    private boolean plantAt(ServerLevel server, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState ground = server.getBlockState(below);
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            Block plant = plantOf(stack);
            if (plant == null)
                continue;
            BlockState state = plant.defaultBlockState();
            boolean till = !state.canSurvive(server, pos) && tillable(ground) && plant != Blocks.NETHER_WART;
            if (till) {
                // Pretend the ground is farmland to ask whether the plant would survive there.
                server.setBlock(below, Blocks.FARMLAND.defaultBlockState(), 2);
                if (!state.canSurvive(server, pos)) {
                    server.setBlock(below, ground, 2);
                    continue;
                }
            } else if (!state.canSurvive(server, pos)) {
                continue;
            }
            server.setBlock(pos, state, 3);
            com.more_recipes.even_more_recipes.nature.genetics.Genetics.setVigorAt(server, pos,
                com.more_recipes.even_more_recipes.nature.genetics.Genetics.vigorOf(inventory.getStackInSlot(slot)));
            inventory.extractItem(slot, 1, false);
            return true;
        }
        return false;
    }

    @Override
    protected void extraGoggleLines(List<Component> tooltip) {
        int seeds = 0;
        for (int i = 0; i < inventory.getSlots(); i++)
            seeds += inventory.getStackInSlot(i).getCount();
        tooltip.add(line(Component.translatable("createevenmorerecipes.nature.farm.seeds", seeds),
            seeds > 0 ? net.minecraft.ChatFormatting.AQUA : net.minecraft.ChatFormatting.RED));
    }
}
