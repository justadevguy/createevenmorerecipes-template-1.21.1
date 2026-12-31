package com.more_recipes.even_more_recipes.frontier.horse_gin;

import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Horse Gin: a wooden post on an andesite base, its shaft out of the top and bottom (axis Y). A Lead with a
 * leashed animal in tow harnesses it (see {@link HorseGinBlockEntity}); a Saddle or horse armour in the harness slot
 * boosts it.
 */
public class HorseGinBlock extends KineticBlock implements IBE<HorseGinBlockEntity> {

    private static final VoxelShape SHAPE = Shapes.or(
        Block.box(1, 0, 1, 15, 3, 15),
        Block.box(4, 3, 4, 12, 13, 12),
        Block.box(6, 13, 6, 10, 16, 10));

    private final FrontierTier tier;

    public HorseGinBlock(Properties properties, FrontierTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == Axis.Y;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public boolean hideStressImpact() {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        boolean lead = stack.is(Items.LEAD);
        if (!lead && HorseGinBlockEntity.harnessOf(stack) == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof HorseGinBlockEntity gin))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (!lead) {
            gin.swapHarness(player, stack);
            return ItemInteractionResult.SUCCESS;
        }

        // Harness an animal the player is leading.
        List<Mob> led = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(7.0), m -> m.getLeashHolder() == player);
        if (led.isEmpty()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.horse_gin.lead_something"), true);
            return ItemInteractionResult.SUCCESS;
        }
        if (gin.hasMob()) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.horse_gin.occupied"), true);
            return ItemInteractionResult.SUCCESS;
        }
        Animal mob = led.stream().filter(m -> m instanceof Animal a && HorseGinBlockEntity.canHarness(a))
            .map(m -> (Animal) m)
            .min(Comparator.comparingDouble(m -> m.distanceToSqr(player))).orElse(null);
        if (mob == null) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.horse_gin.unsuitable"), true);
            return ItemInteractionResult.SUCCESS;
        }
        gin.harness(mob);
        return ItemInteractionResult.SUCCESS;
    }

    /** Sneaking with an empty hand: unharnesses the animal (the lead comes back), then takes the harness item. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof HorseGinBlockEntity gin)
            gin.takeBack(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<HorseGinBlockEntity> getBlockEntityClass() {
        return HorseGinBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends HorseGinBlockEntity> getBlockEntityType() {
        return WorkshopMachines.typeOf(this, switch (tier) {
            case BASE -> HorseGins.HORSE_GIN_BE.get();
            case CALLOY -> HorseGins.CALLOY_HORSE_GIN_BE.get();
            case COMPRESSED -> HorseGins.COMPRESSED_HORSE_GIN_BE.get();
        });
    }
}
