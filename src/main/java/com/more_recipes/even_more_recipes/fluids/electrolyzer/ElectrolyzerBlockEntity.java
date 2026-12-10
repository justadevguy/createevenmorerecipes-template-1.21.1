package com.more_recipes.even_more_recipes.fluids.electrolyzer;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Electrolyzer: splits one fluid into up to three (Purified Brine into Chlorine, Crude Hydrogen and Lye; Distilled
 * Water into Crude Hydrogen and Oxygen). A Workshop machine with an 8000 mB input tank, three 4000 mB output tanks and
 * one electrode slot: it only runs with a Copper Electrode in it, which takes 1 damage per run. Needs {@value #MIN_RPM}
 * RPM and 32 SU per RPM; a recipe's {@code processing_time} is its length at 64 RPM (the base's 16 RPM reference is
 * scaled by 4).
 */
public class ElectrolyzerBlockEntity extends WorkshopMachineBlockEntity<ElectrolyzingRecipe> {

    public static final int MIN_RPM = 64;
    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 32;
    /** One electrode slot (input slot 0), no item outputs. */
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 0).withInputTank(8000).withOutputTanks(3, 4000)
        .withMinRpm(MIN_RPM);
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();
    /** The base reference speed is 16 RPM, recipe times are at 64 RPM. */
    private static final int TIME_SCALE = MIN_RPM / (int) REFERENCE_RPM;

    public ElectrolyzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        this(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    protected ElectrolyzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                      MachineLayout layout) {
        super(type, pos, state, compressed, layout);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Electrolyzers.ELECTROLYZING;
    }

    /** A recipe whose fluid is in the tank, and an electrode in the electrode slot. */
    @Override
    protected boolean matches(ElectrolyzingRecipe recipe) {
        return hasElectrode() && super.matches(recipe);
    }

    /** One run's fluid, then 1 damage to the electrode (it breaks at full wear). */
    @Override
    protected List<ItemStack> consume(ElectrolyzingRecipe recipe) {
        List<ItemStack> remainders = super.consume(recipe);
        ItemStack electrode = inputInv.getStackInSlot(0);
        // Maintenance Cutting Fluid: the electrode may skip this run's wear.
        int wear = level == null ? 1 : com.more_recipes.even_more_recipes.maintenance.MachineBuffs.wearDamage(this, 1, level.random);
        int damage = electrode.getDamageValue() + wear;
        if (wear > 0 && damage >= electrode.getMaxDamage())
            inputInv.setStackInSlot(0, ItemStack.EMPTY);
        else if (wear > 0) {
            ItemStack worn = electrode.copy();
            worn.setDamageValue(damage);
            inputInv.setStackInSlot(0, worn);
        }
        if (level != null)
            com.more_recipes.even_more_recipes.fluids.FluidExpansionAdvancements.CHLOR_ALKALI.get().triggerNear(level, worldPosition);
        return remainders;
    }

    /** Items an electrode slot accepts: the Copper Electrode and (Oil Works) the Graphite Electrode. */
    public static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> ELECTRODES = net.minecraft.tags.TagKey.create(
        net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
            com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.MODID, "electrolyzer_electrodes"));

    public static boolean isElectrode(ItemStack stack) {
        return stack.is(ELECTRODES);
    }

    public boolean hasElectrode() {
        return isElectrode(inputInv.getStackInSlot(0));
    }

    /** Only the electrode goes into the one input slot. */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return isElectrode(stack);
    }

    @Override
    protected int inputSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected int processingTime(ElectrolyzingRecipe recipe) {
        return super.processingTime(recipe) * TIME_SCALE;
    }

    /** Speed factor with a Cold Plate at CHILLED or colder on any side (Fluid Expansion, "Cold"). */
    public static final float COLD_BOOST = 1.5f;

    /** Best Cold Plate level around the block, rescanned on lazy tick (never per tick). */
    private ColdLevel cold = ColdLevel.NONE;

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            cold = ColdLevel.around(level, worldPosition);
    }

    protected float coldBoost() {
        return cold.satisfies(ColdLevel.CHILLED) ? COLD_BOOST : 1.0f;
    }

    @Override
    protected float speedMultiplier() {
        return super.speedMultiplier() * coldBoost();
    }

    /** The electrode is missing while there is fluid to split. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean shown = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack electrode = inputInv.getStackInSlot(0);
        tooltip.add(Component.literal("    ").append(electrode.isEmpty()
            ? Component.translatable("createevenmorerecipes.electrolyzer.no_electrode").withStyle(ChatFormatting.RED)
            : Component.translatable("createevenmorerecipes.electrolyzer.electrode", electrode.getHoverName(),
                electrode.getMaxDamage() - electrode.getDamageValue(), electrode.getMaxDamage())
                .withStyle(ChatFormatting.GRAY)));
        return shown;
    }

    /** Bubbles rising from the cell while it runs. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        level.addParticle(ParticleTypes.BUBBLE, worldPosition.getX() + 0.3 + random.nextDouble() * 0.4,
            worldPosition.getY() + 0.75, worldPosition.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.04, 0);
    }
}
