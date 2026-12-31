package com.more_recipes.even_more_recipes.culinary.chocolate;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * A pot of one tempered chocolate: a bucket gives it {@value #MAX_DIPS} dips, and each dip coats one held item by the matching
 * {@code enrobing} recipe (125 mB a dip, so nothing is gained over the Enrober). No block entity; breaking it loses the chocolate.
 */
public class FonduePotBlock extends Block {

    public static final int MAX_DIPS = 8;

    public enum Flavour implements StringRepresentable {
        DARK, MILK, WHITE, RUBY;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        ExpansionFluid fluid() {
            return switch (this) {
                case DARK -> Chocolate.TEMPERED_DARK;
                case MILK -> Chocolate.TEMPERED_MILK;
                case WHITE -> Chocolate.TEMPERED_WHITE;
                case RUBY -> Chocolate.TEMPERED_RUBY;
            };
        }
    }

    public static final IntegerProperty DIPS = IntegerProperty.create("dips", 0, MAX_DIPS);
    public static final EnumProperty<Flavour> FLAVOUR = EnumProperty.create("flavour", Flavour.class);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 8, 14);

    public FonduePotBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DIPS, 0).setValue(FLAVOUR, Flavour.DARK));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DIPS, FLAVOUR);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        int dips = state.getValue(DIPS);
        if (dips == 0) {
            for (Flavour flavour : Flavour.values()) {
                if (!stack.is(flavour.fluid().source().get().getBucket()))
                    continue;
                if (!level.isClientSide) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                    level.setBlock(pos, state.setValue(FLAVOUR, flavour).setValue(DIPS, MAX_DIPS), Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 0.7f, 1.2f);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        FluidStack chocolate = new FluidStack(state.getValue(FLAVOUR).fluid().source().get(), 1000);
        for (var holder : level.getRecipeManager().getAllRecipesFor(Chocolate.ENROBING.<net.minecraft.world.item.crafting.SingleRecipeInput,
                EnrobingRecipe>getType())) {
            EnrobingRecipe recipe = holder.value();
            if (!recipe.getIngredients().get(0).test(stack) || !recipe.getFluidIngredients().get(0).test(chocolate))
                continue;
            if (!level.isClientSide) {
                ItemStack result = recipe.getRollableResults().get(0).getStack().copy();
                stack.consume(1, player);
                ItemHandlerHelper.giveItemToPlayer(player, result);
                level.setBlock(pos, state.setValue(DIPS, dips - 1), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(DIPS) * 15 / MAX_DIPS;
    }
}
