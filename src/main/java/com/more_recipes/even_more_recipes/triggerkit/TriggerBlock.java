package com.more_recipes.even_more_recipes.triggerkit;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TriggerBlock extends Block implements IBE<TriggerBlockEntity> {
    public static final BooleanProperty ON = BooleanProperty.create("on");
    public static final IntegerProperty ORDER = IntegerProperty.create("order", 1, 4);
    public final TriggerSpec spec;
    private final VoxelShape shape;

    public TriggerBlock(Properties properties, TriggerSpec spec) {
        super(properties);
        this.spec = spec;
        VoxelShape all = Shapes.empty();
        for (double[] b : spec.boxes())
            all = Shapes.or(all, Block.box(b[0], Math.max(b[1], 0), b[2], b[3], b[4], b[5]));
        shape = all;
        registerDefaultState(stateDefinition.any().setValue(ON, false).setValue(ORDER, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON, ORDER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    private void setOff(Level level, BlockPos pos, Player player) {
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> be.activate(player));
    }

    private boolean takes(ItemStack stack) {
        String item = spec.item();
        if (item.startsWith("#"))
            return stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(item.substring(1))));
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(item);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (spec.when() != TriggerSpec.When.USE || !spec.item().isEmpty())
            return InteractionResult.PASS;
        setOff(level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (spec.when() != TriggerSpec.When.USE || spec.item().isEmpty() || !takes(stack) || state.getValue(ON))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && spec.consume()) {
            if (stack.isDamageableItem())
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            else
                stack.consume(1, player);
        }
        setOff(level, pos, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (spec.when() == TriggerSpec.When.STEP && entity instanceof Player player && !player.isSteppingCarefully()
            && !player.isSpectator())
            setOff(level, pos, player);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (spec.when() == TriggerSpec.When.SHOT)
            setOff(level, hit.getBlockPos(), projectile.getOwner() instanceof Player player ? player : null);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (spec.when() == TriggerSpec.When.BREAK && level instanceof ServerLevel && !player.isCreative())
            setOff(level, pos, player);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public Class<TriggerBlockEntity> getBlockEntityClass() {
        return TriggerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends TriggerBlockEntity> getBlockEntityType() {
        return TriggerKit.BLOCKS.get(spec.id()).type();
    }
}
