package com.more_recipes.even_more_recipes.fluids.thermal_store;

import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * One block of a Molten Salt Thermal Store column. {@link #PART} (set when the column forms) picks the frame model;
 * Create's {@link BlazeBurnerBlock#HEAT_LEVEL} is SEETHING on the TOP block while the store serves the machine above it
 * (that is how a Crucible or Basin reads its heat) and NONE otherwise.
 */
public class ThermalStoreBlock extends Block implements IWrenchable, IBE<ThermalStoreBlockEntity> {

    public enum Part implements StringRepresentable {
        SINGLE("single"), BOTTOM("bottom"), MIDDLE("middle"), TOP("top");

        private final String name;

        Part(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        /** True for the block that gives heat upwards. */
        public boolean isTop() {
            return this == SINGLE || this == TOP;
        }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    public ThermalStoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PART, Part.SINGLE).setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(PART, BlazeBurnerBlock.HEAT_LEVEL));
    }

    public static boolean isServing(BlockState state) {
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.SEETHING;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (oldState.getBlock() == state.getBlock() || isMoving)
            return;
        withBlockEntityDo(level, pos, ThermalStoreBlockEntity::updateConnectivity);
    }

    /** Salt goes into the store's input slot, fluid containers fill it; an empty hand takes the salt buffer (else the input). */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, store -> {
                ThermalStoreBlockEntity ctrl = store.getControllerBE();
                if (ctrl == null)
                    return;
                if (!takeAll(ctrl.buffer, player))
                    takeAll(ctrl.saltInput, player);
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (ThermalStoreBlockEntity.isSalt(stack)) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, store -> {
                ThermalStoreBlockEntity ctrl = store.getControllerBE();
                if (ctrl == null)
                    return;
                ItemStack rest = ItemHandlerHelper.insertItem(ctrl.saltInput, stack.copy(), false);
                if (!player.getAbilities().instabuild)
                    player.setItemInHand(hand, rest);
            });
            return ItemInteractionResult.SUCCESS;
        }
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    /** Wrenching the top or bottom face splits the column up again. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (context.getClickedFace().getAxis().isVertical()) {
            BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
            if (be instanceof ThermalStoreBlockEntity store) {
                ConnectivityHandler.splitMulti(store);
                store.removeController(true);
            }
            state = state.setValue(PART, Part.SINGLE).setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE);
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (!(be instanceof ThermalStoreBlockEntity store))
                return;
            if (store.isController() && !level.isClientSide)
                store.dropItems();
            level.removeBlockEntity(pos);
            ConnectivityHandler.splitMulti(store);
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(be -> {
            ThermalStoreBlockEntity ctrl = be.getControllerBE();
            return ctrl == null ? 0 : Mth.lerpDiscrete(ctrl.fillRatio(), 0, 15);
        }).orElse(0);
    }

    @Override
    public Class<ThermalStoreBlockEntity> getBlockEntityClass() {
        return ThermalStoreBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ThermalStoreBlockEntity> getBlockEntityType() {
        return ThermalStores.STORE_BE.get();
    }
}
