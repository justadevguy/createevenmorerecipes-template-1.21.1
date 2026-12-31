package com.more_recipes.even_more_recipes.workshop.meshes;

import net.minecraft.world.item.Item;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.sifter.SiftingRecipe;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A Hand Sieve: one mesh, one stack of material; {@value #SHAKES} clicks sift one item with the dry sifting recipes. */
public class HandSieveBlockEntity extends SmartBlockEntity {

    public static final int SHAKES = 6;

    private ItemStack mesh = ItemStack.EMPTY, material = ItemStack.EMPTY;
    private int shaken;

    public HandSieveBlockEntity(BlockPos pos, BlockState state) {
        super(MeshUpkeep.SIEVE_BE.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public ItemStack mesh() {
        return mesh;
    }

    public ItemStack material() {
        return material;
    }

    /** The dry recipe for this material on the fitted mesh, or null. */
    private SiftingRecipe recipeFor(ItemStack stack) {
        if (mesh.isEmpty() || level == null)
            return null;
        RecipeType<SiftingRecipe> type = Sifters.SIFTING.getType();
        for (RecipeHolder<SiftingRecipe> holder : level.getRecipeManager().getAllRecipesFor(type)) {
            SiftingRecipe recipe = holder.value();
            if (!recipe.isWet() && recipe.usesMaterial(stack) && recipe.mesh().test(mesh))
                return recipe;
        }
        return null;
    }

    /** Whether a click with this stack does something. The client knows the mesh and recipes too. */
    public boolean accepts(ItemStack stack) {
        return stack.is(MeshUpkeep.HAND_SIEVE_MESHES) || (recipeFor(stack) != null
            && (material.isEmpty() || ItemStack.isSameItemSameComponents(material, stack)));
    }

    public void insert(Player player, ItemStack held) {
        if (held.is(MeshUpkeep.HAND_SIEVE_MESHES)) {
            ItemStack old = mesh;
            mesh = held.split(1);
            if (!old.isEmpty())
                player.getInventory().placeItemBackInInventory(old);
        } else {
            int moved = Math.min(held.getCount(), held.getMaxStackSize() - material.getCount());
            if (moved <= 0)
                return;
            if (material.isEmpty())
                material = held.split(moved);
            else {
                material.grow(moved);
                held.shrink(moved);
            }
        }
        shaken = 0;
        notifyUpdate();
    }

    public void takeAll(Player player) {
        ItemStack oldMesh = mesh, oldMaterial = material;
        mesh = ItemStack.EMPTY;
        material = ItemStack.EMPTY;
        shaken = 0;
        player.getInventory().placeItemBackInInventory(oldMesh);
        player.getInventory().placeItemBackInInventory(oldMaterial);
        notifyUpdate();
    }

    public void shake(Player player) {
        SiftingRecipe recipe = material.isEmpty() ? null : recipeFor(material);
        if (recipe == null || !(level instanceof ServerLevel server)) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.hand_sieve."
                + (mesh.isEmpty() ? "no_mesh" : "no_material")), true);
            return;
        }
        BlockState dust = material.getItem() instanceof BlockItem block ? block.getBlock().defaultBlockState()
            : Blocks.GRAVEL.defaultBlockState();
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dust), worldPosition.getX() + 0.5,
            worldPosition.getY() + 0.7, worldPosition.getZ() + 0.5, 8, 0.25, 0.05, 0.25, 0);
        level.playSound(null, worldPosition, SoundEvents.GRAVEL_STEP, SoundSource.BLOCKS, 0.6f,
            0.9f + level.random.nextFloat() * 0.3f);
        if (++shaken < SHAKES) {
            setChanged();
            return;
        }
        shaken = 0;
        List<ItemStack> results = new ArrayList<>(recipe.rollResults(MeshCoatings.has(mesh, MeshCoatings.GILDED)
            ? MeshCoatings.gild(recipe.getRollableResults()) : recipe.getRollableResults(), level.random));
        results.addAll(MeshCoatings.rollTags(recipe, level.random));
        for (ItemStack result : results)
            Block.popResource(level, worldPosition.above(), result);
        material.shrink(1);
        Item kind = mesh.getItem();
        boolean broke = MeshCoatings.wear(mesh, server);
        if (broke)
            Block.popResource(level, worldPosition.above(), MeshFrameItem.of(kind));
        if (broke)
            level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8f, 1);
        notifyUpdate();
    }

    @Override
    public void destroy() {
        super.destroy();
        for (ItemStack stack : new ItemStack[] {mesh, material})
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Mesh", mesh.saveOptional(registries));
        tag.put("Material", material.saveOptional(registries));
        tag.putInt("Shaken", shaken);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        mesh = ItemStack.parseOptional(registries, tag.getCompound("Mesh"));
        material = ItemStack.parseOptional(registries, tag.getCompound("Material"));
        shaken = tag.getInt("Shaken");
    }
}
