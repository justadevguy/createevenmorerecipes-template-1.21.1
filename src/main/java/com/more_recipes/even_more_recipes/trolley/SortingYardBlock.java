package com.more_recipes.even_more_recipes.trolley;

import java.util.EnumMap;
import java.util.Map;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Sorting Yard: a rail switch with up to six sorted exits. Click a face with a Package Filter that has an address
 * to give that exit the address (globs work, as in a Tube Port); a trolley whose address matches leaves through the
 * matching exits only, every other trolley through the exits that have no address. A wrench click on a face clears it
 * (as does an empty-handed sneak click). The six {@code sorted_<dir>} properties only draw a marker on the exits that have an address.
 */
public class SortingYardBlock extends RailPartBlock<SortingYardBlockEntity> {

    public static final Map<Direction, BooleanProperty> SORTED = new EnumMap<>(Direction.class);

    static {
        for (Direction dir : Direction.values())
            SORTED.put(dir, BooleanProperty.create("sorted_" + dir.getSerializedName()));
    }

    private static final VoxelShape CORE = Block.box(3, 3, 3, 13, 13, 13);

    public SortingYardBlock(Properties properties) {
        super(properties);
        BlockState state = defaultBlockState();
        for (Direction dir : Direction.values())
            state = state.setValue(SORTED.get(dir), false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        for (Direction dir : Direction.values())
            builder.add(SORTED.get(dir));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!AllItems.PACKAGE_FILTER.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        String address = PackageItem.getAddress(stack);
        if (address.isBlank())
            return ItemInteractionResult.FAIL;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, yard -> yard.setAddress(hit.getDirection(), address));
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, yard -> yard.setAddress(hit.getDirection(), ""));
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            withBlockEntityDo(level, context.getClickedPos(), yard -> yard.setAddress(context.getClickedFace(), ""));
            IWrenchable.playRotateSound(level, context.getClickedPos());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected VoxelShape coreShape(BlockState state) {
        return CORE;
    }

    @Override
    public Class<SortingYardBlockEntity> getBlockEntityClass() {
        return SortingYardBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SortingYardBlockEntity> getBlockEntityType() {
        return Trolleys.YARD_BE.get();
    }

    /** Re-reads the network after an address changed (the exits a trolley may take changed). */
    static void changed(PneumaticNodeBlockEntity yard) {
        yard.invalidateNetwork();
    }
}
