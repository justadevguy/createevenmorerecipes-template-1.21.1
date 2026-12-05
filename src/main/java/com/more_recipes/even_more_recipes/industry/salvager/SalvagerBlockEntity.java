package com.more_recipes.even_more_recipes.industry.salvager;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The Salvager and the Compressed Salvager: break tools, armor and other equipment back into raw materials. One input
 * slot and a 9 slot output buffer (Compressed: 18, and up to 16 runs, such as a stack of rails, per cycle).
 * <p>
 * The recipe's results are what a full-durability item returns. At run time every result count is multiplied by the
 * item's remaining durability, {@code (max - damage) / max} (1 for an item without durability), rounded down, and the
 * fractional remainder is the chance of one more. Enchantments are destroyed: use the Enchantment Extractor first.
 */
public class SalvagerBlockEntity extends WorkshopMachineBlockEntity<SalvagingRecipe> {

    /** Stress per RPM (Compressed: x8). */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 9);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    // Whether the roll that is about to be consumed holds netherite scrap, and whether the cycle's accepted runs did.
    private boolean pendingScrap;
    private boolean scrapThisCycle;

    public SalvagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Salvagers.SALVAGING;
    }

    /** The remaining durability of a stack, 0 to 1; 1 for an item without durability. */
    public static double durabilityFraction(ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0)
            return 1;
        return Math.max(0, stack.getMaxDamage() - stack.getDamageValue()) / (double) stack.getMaxDamage();
    }

    /** {@code count} scaled by {@code fraction}, rounded down with the remainder as the chance of one more. */
    public static int scale(int count, double fraction, RandomSource random) {
        double exact = count * fraction;
        int whole = (int) Math.floor(exact);
        return random.nextDouble() < exact - whole ? whole + 1 : whole;
    }

    /** The salvaged item: the one the recipe's ingredient takes out of the input slot. */
    private ItemStack salvagedItem(SalvagingRecipe recipe) {
        int[] used = plan(recipe.getIngredients());
        if (used != null)
            for (int slot = 0; slot < used.length; slot++)
                if (used[slot] > 0)
                    return inputInv.getStackInSlot(slot);
        return ItemStack.EMPTY;
    }

    @Override
    protected List<ItemStack> rollItemResults(SalvagingRecipe recipe) {
        double fraction = durabilityFraction(salvagedItem(recipe));
        List<ItemStack> results = new ArrayList<>();
        pendingScrap = false;
        for (ProcessingOutput output : recipe.getRollableResults()) {
            ItemStack rolled = output.rollOutput(level.random);
            if (rolled.isEmpty())
                continue;
            int count = fraction >= 1 ? rolled.getCount() : scale(rolled.getCount(), fraction, level.random);
            if (count <= 0)
                continue;
            if (rolled.is(Items.NETHERITE_SCRAP))
                pendingScrap = true;
            results.add(rolled.copyWithCount(count));
        }
        return results;
    }

    @Override
    protected List<ItemStack> consume(SalvagingRecipe recipe) {
        // Called right after the roll above was accepted.
        scrapThisCycle |= pendingScrap;
        return super.consume(recipe);
    }

    @Override
    protected void onRunsCompleted(SalvagingRecipe recipe, int runs) {
        if (level instanceof ServerLevel server) {
            Vec3 at = Vec3.atCenterOf(worldPosition);
            server.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.5f,
                0.8f + level.random.nextFloat() * 0.3f);
            if (scrapThisCycle)
                FanAdvancements.awardNear(server, at, "industry/scrap_heap");
        }
        scrapThisCycle = false;
    }

    /** Sparks flying off the blade while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(2) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.3;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.3;
        double y = worldPosition.getY() + 0.85 + random.nextDouble() * 0.2;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, Math.cos(angle) * 0.12, 0.08 + random.nextDouble() * 0.06,
            Math.sin(angle) * 0.12);
        if (random.nextInt(4) == 0)
            level.addParticle(ParticleTypes.CRIT, x, y, z, Math.cos(angle) * 0.2, 0.15, Math.sin(angle) * 0.2);
    }
}
