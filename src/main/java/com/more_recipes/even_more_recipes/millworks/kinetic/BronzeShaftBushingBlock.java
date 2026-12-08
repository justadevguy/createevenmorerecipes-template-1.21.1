package com.more_recipes.even_more_recipes.millworks.kinetic;

import java.util.Set;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.AbstractShaftBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

/**
 * A shaft with a bronze collar. Greased with Grease, Gear Grease, Synthetic Grease or Blazing Grease it lowers the
 * stress of its whole network a little ({@link BronzeShaftBushingBlockEntity}). Not bracketable (its own plain block
 * entity); the shaft turns through the collar model.
 */
public class BronzeShaftBushingBlock extends AbstractShaftBlock {

    public static final BooleanProperty GREASED = BooleanProperty.create("greased");

    private static final Set<String> GREASES = Set.of("grease", "gear_grease", "synthetic_grease", "blazing_grease");

    private static final VoxelShape SHAPE_X = Block.box(0, 4, 4, 16, 12, 12);
    private static final VoxelShape SHAPE_Y = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape SHAPE_Z = Block.box(4, 4, 0, 12, 12, 16);

    public BronzeShaftBushingBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(GREASED, false));
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(GREASED));
    }

    @Override
    public BlockEntityType<? extends KineticBlockEntity> getBlockEntityType() {
        return MillKinetics.BRONZE_SHAFT_BUSHING_BE.get();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Axis axis = state.getValue(BlockStateProperties.AXIS);
        return axis == Axis.X ? SHAPE_X : axis == Axis.Y ? SHAPE_Y : SHAPE_Z;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (!isGrease(stack) || player.isShiftKeyDown() || !player.mayBuild())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.getBlockEntity(pos) instanceof BronzeShaftBushingBlockEntity bushing) {
            if (level.isClientSide)
                return bushing.canGrease() ? ItemInteractionResult.SUCCESS : ItemInteractionResult.CONSUME;
            if (bushing.grease()) {
                if (!player.isCreative())
                    stack.shrink(1);
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.CONSUME;
    }

    /** Our four greases, by id. */
    public static boolean isGrease(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(CreateEvenMoreRecipes.MODID) && GREASES.contains(id.getPath());
    }
}
