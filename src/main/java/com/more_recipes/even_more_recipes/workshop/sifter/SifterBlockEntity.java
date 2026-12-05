package com.more_recipes.even_more_recipes.workshop.sifter;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Kinetic Sifter: shakes dirt, gravel, sand and soul sand through a mesh. Input slot 0 takes the material (one is
 * used per run), slot 1 (limit 1) the mesh. The mesh is not consumed: every run wears it by 1 durability, and a mesh
 * that reaches 0 breaks. Which recipe runs depends on the material AND the mesh (better meshes are faster and luckier,
 * see {@code tools/workshop/gen_sifter_recipes.py}). The Compressed Sifter does up to 16 runs per cycle, each wearing
 * the mesh. Everything else is the Workshop machine base.
 */
public class SifterBlockEntity extends WorkshopMachineBlockEntity<SiftingRecipe> {

    /** Stress per RPM; the Compressed sifter has 8x. */
    public static final double STRESS_IMPACT = 4;
    public static final int MATERIAL_SLOT = 0;
    public static final int MESH_SLOT = 1;
    public static final MachineLayout LAYOUT = MachineLayout.items(2, 12);
    /** 24 output slots, up to 16 runs per cycle (and, from the flag, 2x speed). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public SifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Sifters.SIFTING;
    }

    // ---- Matching and wear --------------------------------------------------------------------------------------

    @Override
    protected boolean matches(SiftingRecipe recipe) {
        ItemStack material = inputInv.getStackInSlot(MATERIAL_SLOT);
        ItemStack mesh = inputInv.getStackInSlot(MESH_SLOT);
        return !material.isEmpty() && !mesh.isEmpty() && recipe.usesMaterial(material) && recipe.mesh().test(mesh);
    }

    /** One run: 1 material, and the mesh loses 1 durability (it breaks at 0). No crafting remainders. */
    @Override
    protected List<ItemStack> consume(SiftingRecipe recipe) {
        inputInv.extractItem(MATERIAL_SLOT, 1, false);
        wearMesh();
        return List.of();
    }

    @Override
    protected List<ItemStack> remainders(SiftingRecipe recipe) {
        return List.of();
    }

    private void wearMesh() {
        ItemStack worn = inputInv.getStackInSlot(MESH_SLOT).copy();
        if (worn.isEmpty() || !(level instanceof ServerLevel server))
            return;
        boolean[] broke = {false};
        worn.hurtAndBreak(1, server, null, item -> broke[0] = true);
        inputInv.setStackInSlot(MESH_SLOT, worn);
        if (broke[0])
            level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8f, 1f);
    }

    @Override
    protected int inputSlotLimit(int slot) {
        return slot == MESH_SLOT ? 1 : 64;
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        for (RecipeHolder<SiftingRecipe> holder : recipes()) {
            SiftingRecipe recipe = holder.value();
            if (slot == MESH_SLOT ? recipe.mesh().test(stack) : recipe.usesMaterial(stack))
                return true;
        }
        return false;
    }

    @Override
    protected void onRunsCompleted(SiftingRecipe recipe, int runs) {
        if (level != null)
            level.playSound(null, worldPosition, SoundEvents.GRAVEL_STEP, SoundSource.BLOCKS, 0.5f, 0.9f + level.random.nextFloat() * 0.3f);
    }

    // ---- Hand interaction ---------------------------------------------------------------------------------------

    /** True if the sifter takes this item in its material or mesh slot. */
    public boolean accepts(ItemStack stack) {
        return canInsert(MATERIAL_SLOT, stack) || canInsert(MESH_SLOT, stack);
    }

    public boolean hasMesh() {
        return !inputInv.getStackInSlot(MESH_SLOT).isEmpty();
    }

    /** Server: gives the mesh to the player. */
    public void giveMeshTo(Player player) {
        ItemStack mesh = inputInv.getStackInSlot(MESH_SLOT).copy();
        inputInv.setStackInSlot(MESH_SLOT, ItemStack.EMPTY);
        player.getInventory().placeItemBackInInventory(mesh);
        notifyUpdate();
    }

    /**
     * Server: a click with the item in {@code hand}. A mesh goes into the mesh slot (the old one is handed back), a
     * material fills the material slot as far as it fits.
     */
    public void insertFrom(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (canInsert(MESH_SLOT, held)) {
            ItemStack old = inputInv.getStackInSlot(MESH_SLOT).copy();
            inputInv.setStackInSlot(MESH_SLOT, held.copyWithCount(1));
            if (!player.isCreative())
                held.shrink(1);
            if (!old.isEmpty())
                player.getInventory().placeItemBackInInventory(old);
        } else if (canInsert(MATERIAL_SLOT, held)) {
            ItemStack rest = inputInv.insertItem(MATERIAL_SLOT, held.copy(), false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
        }
        notifyUpdate();
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Crumbs of the material fly up from the sieve while it shakes. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 2 : 4) != 0)
            return;
        if (!(inputInv.getStackInSlot(MATERIAL_SLOT).getItem() instanceof BlockItem block))
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double radius = random.nextDouble() * 0.3;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, block.getBlock().defaultBlockState()),
            worldPosition.getX() + 0.5 + Math.cos(angle) * radius, worldPosition.getY() + 0.62,
            worldPosition.getZ() + 0.5 + Math.sin(angle) * radius, 0, 0.05, 0);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack mesh = inputInv.getStackInSlot(MESH_SLOT);
        tooltip.add(Component.literal("    ").append(mesh.isEmpty()
            ? Component.translatable("createevenmorerecipes.sifter.no_mesh").withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.sifter.mesh", mesh.getHoverName(),
                mesh.getMaxDamage() - mesh.getDamageValue(), mesh.getMaxDamage()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}
