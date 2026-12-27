package com.more_recipes.even_more_recipes.benchkit;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** Up to four ingredients and the strokes made on them; the recipes are of the bench's own type. */
public class BenchBlockEntity extends BlockEntity {

    public static final int SLOTS = 4;
    private static final String KEY = "createevenmorerecipes.bench.";

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int strokes;

    public BenchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public List<ItemStack> items() {
        return items;
    }

    private BenchSpec spec() {
        return ((BenchBlock) getBlockState().getBlock()).spec();
    }

    boolean isTool(ItemStack stack) {
        String tool = spec().tool();
        if (tool == null)
            return false;
        return tool.startsWith("#") ? stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(tool.substring(1))))
            : BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(ResourceLocation.parse(tool));
    }

    private List<ProcessingRecipe<?, ?>> recipes() {
        RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(
            ResourceLocation.fromNamespaceAndPath(BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock()).getNamespace(), spec().id()));
        List<ProcessingRecipe<?, ?>> found = new ArrayList<>();
        for (RecipeHolder<?> holder : allOf(type))
            if (holder.value() instanceof ProcessingRecipe<?, ?> recipe)
                found.add(recipe);
        return found;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private List<RecipeHolder<?>> allOf(RecipeType<?> type) {
        return (List) level.getRecipeManager().getAllRecipesFor((RecipeType) type);
    }

    /** Whether some recipe wants this item. */
    boolean takes(ItemStack stack) {
        return recipes().stream().anyMatch(recipe -> recipe.getIngredients().stream().anyMatch(i -> i.test(stack)));
    }

    /** The recipe the laid items are exactly, or null. */
    private @Nullable ProcessingRecipe<?, ?> match() {
        List<ItemStack> laid = items.stream().filter(s -> !s.isEmpty()).toList();
        for (ProcessingRecipe<?, ?> recipe : recipes())
            if (recipe.getIngredients().size() == laid.size() && pairs(recipe.getIngredients(), laid, 0, new boolean[laid.size()]))
                return recipe;
        return null;
    }

    private static boolean pairs(List<Ingredient> wanted, List<ItemStack> laid, int next, boolean[] used) {
        if (next == wanted.size())
            return true;
        for (int i = 0; i < laid.size(); i++)
            if (!used[i] && wanted.get(next).test(laid.get(i))) {
                used[i] = true;
                if (pairs(wanted, laid, next + 1, used))
                    return true;
                used[i] = false;
            }
        return false;
    }

    void lay(Player player, ItemStack held) {
        for (int i = 0; i < SLOTS; i++)
            if (items.get(i).isEmpty()) {
                items.set(i, held.copyWithCount(1));
                if (!player.getAbilities().instabuild)
                    held.shrink(1);
                strokes = 0;
                sound(SoundEvents.ITEM_FRAME_ADD_ITEM, 1f);
                sync();
                return;
            }
        player.displayClientMessage(Component.translatable(KEY + "full"), true);
    }

    void takeBack(Player player) {
        for (int i = SLOTS - 1; i >= 0; i--)
            if (!items.get(i).isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, items.get(i));
                items.set(i, ItemStack.EMPTY);
                strokes = 0;
                sync();
                return;
            }
    }

    /** One stroke of work; the last one turns the ingredients into the results. */
    void work(Player player, ItemStack tool) {
        ProcessingRecipe<?, ?> recipe = match();
        if (recipe == null) {
            player.displayClientMessage(Component.translatable(KEY + "no_recipe"), true);
            return;
        }
        if (spec().tool() != null && !isTool(tool)) {
            player.displayClientMessage(Component.translatable(KEY + "needs_tool"), true);
            return;
        }
        if (tool.isDamageableItem())
            tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        sound(SoundEvents.WOOD_HIT, 0.8f + level.random.nextFloat() * 0.4f);
        for (ItemStack stack : items)
            if (!stack.isEmpty() && level instanceof ServerLevel server)
                server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, stack.copy()), worldPosition.getX() + 0.5,
                    worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 3, 0.2, 0.05, 0.2, 0.05);
        if (++strokes < spec().strokes()) {
            player.displayClientMessage(Component.translatable(KEY + "progress", strokes, spec().strokes()), true);
            setChanged();
            return;
        }
        List<ItemStack> results = new ArrayList<>(recipe.rollResults(level.random));
        for (ItemStack stack : items)
            if (!stack.isEmpty() && stack.hasCraftingRemainingItem())
                results.add(stack.getCraftingRemainingItem());
        items.clear();
        strokes = 0;
        for (ItemStack result : results)
            ItemHandlerHelper.giveItemToPlayer(player, result);
        sound(SoundEvents.ITEM_PICKUP, 1f);
        sync();
    }

    private void sound(net.minecraft.sounds.SoundEvent sound, float pitch) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.7f, pitch);
    }

    private void sync() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, true, registries);
        tag.putInt("Strokes", strokes);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        strokes = tag.getInt("Strokes");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
