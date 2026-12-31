package com.more_recipes.even_more_recipes.pyro.fireworks;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.pyro.Ignitable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Containers;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mortar Tube and Mortar Rack: one block class, {@link Kind} sets the slots. Right-click with an Aerial Shell loads it, an empty hand
 * takes the last one back, an ignition tool (Flint Striker, Tinderbox, Oil Lighter) lights the fuse, a redstone signal change fires it
 * (see {@link MortarBlockEntity}). The four {@code sN} properties show which slots are loaded.
 */
public class MortarBlock extends Block implements EntityBlock, Ignitable {

    public static final BooleanProperty S0 = BooleanProperty.create("s0");
    public static final BooleanProperty S1 = BooleanProperty.create("s1");
    public static final BooleanProperty S2 = BooleanProperty.create("s2");
    public static final BooleanProperty S3 = BooleanProperty.create("s3");
    public static final BooleanProperty[] LOADED = {S0, S1, S2, S3};

    /** Per kind: id, shell slots, shape. */
    public enum Kind {
        TUBE("mortar_tube", 1, Block.box(4, 0, 4, 12, 14, 12)),
        RACK("mortar_rack", 4, Block.box(0, 0, 0, 16, 13, 16));

        private final String id;
        private final int slots;
        private final VoxelShape shape;

        Kind(String id, int slots, VoxelShape shape) {
            this.id = id;
            this.slots = slots;
            this.shape = shape;
        }

        public String id() { return id; }
        public int slots() { return slots; }
    }

    private final Kind kind;

    public MortarBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(stateDefinition.any().setValue(S0, false).setValue(S1, false).setValue(S2, false).setValue(S3, false));
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(S0, S1, S2, S3);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return kind.shape;
    }

    // ---- Lighting ---------------------------------------------------------------------------------------------------------

    @Override
    public boolean canIgnite(Level level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof MortarBlockEntity mortar && mortar.loadedCount() > 0 && !mortar.isQueued();
    }

    @Override
    public boolean ignite(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (!(level.getBlockEntity(pos) instanceof MortarBlockEntity mortar))
            return false;
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1f, 1f);
        mortar.queueAll(MortarBlockEntity.FUSE);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return true;
    }

    // ---- Use --------------------------------------------------------------------------------------------------------------

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!ShellItem.isShell(stack) || !(level.getBlockEntity(pos) instanceof MortarBlockEntity mortar))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && mortar.load(stack)) {
            if (!player.isCreative())
                stack.shrink(1);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 0.8f);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MortarBlockEntity mortar) || mortar.loadedCount() == 0)
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            ItemStack taken = mortar.unload();
            if (!taken.isEmpty())
                player.getInventory().placeItemBackInInventory(taken);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // ---- Redstone, drops, ticking -----------------------------------------------------------------------------------------

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MortarBlockEntity mortar)
            mortar.onSignal(level.getBestNeighborSignal(pos));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MortarBlockEntity mortar ? mortar.loadedCount() * 15 / kind.slots() : 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MortarBlockEntity mortar)
            for (ItemStack shell : mortar.drops())
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), shell);
        super.onRemove(state, level, pos, newState, moving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MortarBlockEntity(PyroFireworks.MORTAR_BE.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != PyroFireworks.MORTAR_BE.get() ? null : (lvl, pos, st, be) -> ((MortarBlockEntity) be).serverTick();
    }
}
