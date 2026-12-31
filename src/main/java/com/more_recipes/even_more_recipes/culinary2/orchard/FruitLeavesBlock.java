package com.more_recipes.even_more_recipes.culinary2.orchard;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The leaves of a Culinary II fruit tree. A leaf is ripe or not ({@code ripe}): an unripe leaf ripens on a random tick (1 in
 * {@code odds}), a right click on a ripe leaf picks the fruit and makes it unripe again. A ripe leaf also drops one fruit when it is
 * broken (the loot table). Ripe leaves are not random-ticked for ripening: {@link #isRandomlyTicking} is true only while a leaf is
 * unripe (or decaying), so a picked-out tree costs nothing. Everything else is vanilla {@link LeavesBlock} (decay, shears, waterlogging).
 */
public class FruitLeavesBlock extends LeavesBlock {

    public static final BooleanProperty RIPE = BooleanProperty.create("ripe");

    private final Supplier<Item> fruit;
    private final int minCount;
    private final int maxCount;
    private final int odds;

    public FruitLeavesBlock(Properties properties, Supplier<Item> fruit, int minCount, int maxCount, int odds) {
        super(properties);
        this.fruit = fruit;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.odds = odds;
        registerDefaultState(defaultBlockState().setValue(RIPE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RIPE);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(RIPE) || super.isRandomlyTicking(state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random); // decay: may remove the leaf
        BlockState now = level.getBlockState(pos);
        if (now.is(this) && !now.getValue(RIPE) && random.nextInt(odds) == 0)
            level.setBlock(pos, now.setValue(RIPE, true), 2);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(RIPE))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            int count = minCount + level.random.nextInt(maxCount - minCount + 1);
            popResource(level, pos, new ItemStack(fruit.get(), count));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0f,
                0.8f + level.random.nextFloat() * 0.4f);
            level.setBlock(pos, state.setValue(RIPE, false), 2);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
