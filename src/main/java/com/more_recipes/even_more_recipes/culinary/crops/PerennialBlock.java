package com.more_recipes.even_more_recipes.culinary.crops;

import java.util.function.Supplier;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A bush that bears again and again (Tea Bush, Grape Trellis): it grows exactly like a sweet berry bush (four stages, the
 * ripe one is {@code age = 3}) and a right click on a ripe or half-ripe plant picks its produce and sets it back to stage 1.
 * Because it is a {@link SweetBerryBushBlock}, Create's Mechanical Harvester and the Nature Crop Harvester / Planter already
 * handle it (the harvester cuts a ripe bush back to stage 1 and keeps the plant). Unlike its parent it does not hurt.
 */
public class PerennialBlock extends SweetBerryBushBlock {

    private final Supplier<Item> produce;
    private final Supplier<Item> cuttings;

    public PerennialBlock(Properties properties, Supplier<Item> produce, Supplier<Item> cuttings) {
        super(properties);
        this.produce = produce;
        this.cuttings = cuttings;
    }

    /** Only used by the registry-codec machinery, never at run time. */
    @Override
    public MapCodec<SweetBerryBushBlock> codec() {
        return SweetBerryBushBlock.CODEC;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(cuttings.get());
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // A tea bush or a vine does not prick: no slowing, no damage.
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int age = state.getValue(AGE);
        if (age <= 1)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            int count = 1 + level.random.nextInt(2) + (age == MAX_AGE ? 1 : 0);
            popResource(level, pos, new ItemStack(produce.get(), count));
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0f,
                0.8f + level.random.nextFloat() * 0.4f);
            BlockState picked = state.setValue(AGE, 1);
            level.setBlock(pos, picked, 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
