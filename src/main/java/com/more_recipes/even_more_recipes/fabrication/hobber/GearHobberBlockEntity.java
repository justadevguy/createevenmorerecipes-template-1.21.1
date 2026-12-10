package com.more_recipes.even_more_recipes.fabrication.hobber;

import com.more_recipes.even_more_recipes.maintenance.CuttingMachine;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Gear Hobber (Steel tier): cuts gears, cogwheels and gearboxes out of metal, wood and casings at a better yield than
 * crafting. A Workshop-base machine turned by a shaft from below (8 SU per RPM).
 * <p>
 * Input slots 0 to {@value #MATERIAL_SLOTS} - 1 take the materials of a recipe (a repeated ingredient entry is a count),
 * slot {@value #HOB_SLOT} (limit 1) a <b>Hob</b>. The Hob is not an ingredient and any Hob works every recipe: the tier is
 * only how long it lasts. Every run wears it by 1 durability (so Unbreaking applies) and a Hob that reaches 0 breaks
 * (advancement {@code fabrication/worn_hob}). Without a Hob nothing runs.
 * <p>
 * <b>Coolant</b>: the input tank (1000 mB) takes only {@code createevenmorerecipes:coolant} (fill only, from pipes, a
 * click with a container or a Mechanical Arm's canister). Every run drinks {@value #COOLANT_PER_RUN} mB, and the Hobber
 * runs at {@value #COOLANT_SPEED}x speed as long as the tank holds any (advancement {@code fabrication/cool_cuts}).
 * <p>
 * <b>Filter</b> (top face, as the Trip Hammer's): picks the product by the first result; with no filter the recipe that
 * matches first by id runs.
 */
public class GearHobberBlockEntity extends WorkshopMachineBlockEntity<HobbingRecipe> implements CuttingMachine {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final int MATERIAL_SLOTS = 4;
    public static final int HOB_SLOT = 4;
    public static final int COOLANT_CAPACITY = 1000;
    public static final int COOLANT_PER_RUN = 1;
    public static final float COOLANT_SPEED = 2;
    public static final MachineLayout LAYOUT = MachineLayout.items(MATERIAL_SLOTS + 1, 6).withInputTank(COOLANT_CAPACITY);

    private FilteringBehaviour filtering;
    /** Advancement bookkeeping: a consumed run of the current cycle drank Coolant. */
    private boolean coolantThisCycle;

    public GearHobberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return GearHobbers.HOBBING;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .forRecipes()
            .withCallback(filter -> researchSoon());
        behaviours.add(filtering);
    }

    /** The filter changed: have the base look for the recipe again (an unchanged slot write marks the inputs changed). */
    private void researchSoon() {
        if (level == null || level.isClientSide || inputInv == null)
            return;
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                inputInv.setStackInSlot(slot, stack);
                return;
            }
        }
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private record Sorted(RecipeManager manager, List<RecipeHolder<HobbingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    /** By recipe id, so with no filter the first match by id runs. */
    @Override
    protected List<RecipeHolder<HobbingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<HobbingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator.comparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    /** True if the filter is empty or accepts the recipe's first result. */
    private boolean filterAllows(HobbingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        var results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    /** A Hob with uses left, the filter's product, and one run of the ingredients. */
    @Override
    protected boolean matches(HobbingRecipe recipe) {
        ItemStack hob = inputInv.getStackInSlot(HOB_SLOT);
        if (hob.isEmpty() || !hob.is(GearHobbers.HOBS))
            return false;
        return filterAllows(recipe) && super.matches(recipe);
    }

    // ---- Wear and Coolant ---------------------------------------------------------------------------------------

    /** One run: its ingredients, 1 mB of Coolant if there is any, and 1 durability of the Hob. */
    @Override
    protected List<ItemStack> consume(HobbingRecipe recipe) {
        List<ItemStack> remainders = super.consume(recipe);
        if (inputTank != null && inputTank.getFluidAmount() >= COOLANT_PER_RUN) {
            inputTank.drain(COOLANT_PER_RUN, IFluidHandler.FluidAction.EXECUTE);
            coolantThisCycle = true;
        }
        wearHob();
        return remainders;
    }

    private void wearHob() {
        ItemStack worn = inputInv.getStackInSlot(HOB_SLOT).copy();
        if (worn.isEmpty() || !(level instanceof ServerLevel server))
            return;
        if (MachineBuffs.wearDamage(this, 1, level.random) <= 0)
            return; // Maintenance Cutting Fluid
        boolean[] broke = {false};
        worn.hurtAndBreak(1, server, null, item -> broke[0] = true);
        inputInv.setStackInSlot(HOB_SLOT, worn);
        if (broke[0]) {
            machineSound(SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8f, 1f);
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "fabrication/worn_hob");
        }
    }

    /** Double speed while the tank holds Coolant. */
    @Override
    protected float speedMultiplier() {
        return inputTank != null && !inputTank.isEmpty() ? COOLANT_SPEED : 1;
    }

    public boolean hasCoolant() {
        return inputTank != null && !inputTank.isEmpty();
    }

    @Override
    protected boolean acceptsFluid(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid().isSame(IndustryFluids.COOLANT.source().get());
    }

    @Override
    protected void onRunsCompleted(HobbingRecipe recipe, int runs) {
        if (coolantThisCycle && level instanceof ServerLevel server)
            FanAdvancements.awardNear(server, Vec3.atCenterOf(worldPosition), "fabrication/cool_cuts");
        coolantThisCycle = false;
        if (level != null)
            machineSound(SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.3f,
                1.2f + level.random.nextFloat() * 0.3f);
    }

    // ---- Slots --------------------------------------------------------------------------------------------------

    @Override
    protected int inputSlotLimit(int slot) {
        return slot == HOB_SLOT ? 1 : 64;
    }

    /** The Hob slot takes only Hobs; the material slots take what some recipe uses (never a Hob). */
    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        if (slot == HOB_SLOT)
            return stack.is(GearHobbers.HOBS);
        return !stack.is(GearHobbers.HOBS) && super.canInsert(slot, stack);
    }

    // ---- Hand interaction ---------------------------------------------------------------------------------------

    /** True if the Hobber takes this item in a material or the Hob slot. */
    public boolean accepts(ItemStack stack) {
        return canInsert(HOB_SLOT, stack) || canInsert(0, stack);
    }

    /** The product filter on top (empty when none). */
    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    public boolean hasHob() {
        return !inputInv.getStackInSlot(HOB_SLOT).isEmpty();
    }

    /** Server: gives the Hob to the player. */
    public void giveHobTo(Player player) {
        ItemStack hob = inputInv.getStackInSlot(HOB_SLOT).copy();
        inputInv.setStackInSlot(HOB_SLOT, ItemStack.EMPTY);
        player.getInventory().placeItemBackInInventory(hob);
        notifyUpdate();
    }

    /** Server: a click with the item in {@code hand}. A Hob goes into the Hob slot (the old one is handed back), material fills the material slots. */
    public void insertFrom(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (canInsert(HOB_SLOT, held)) {
            ItemStack old = inputInv.getStackInSlot(HOB_SLOT).copy();
            inputInv.setStackInSlot(HOB_SLOT, held.copyWithCount(1));
            if (!player.isCreative())
                held.shrink(1);
            if (!old.isEmpty())
                player.getInventory().placeItemBackInInventory(old);
        } else {
            ItemStack rest = held.copy();
            for (int slot = 0; slot < MATERIAL_SLOTS && !rest.isEmpty(); slot++)
                rest = itemHandler().insertItem(slot, rest, false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
        }
        notifyUpdate();
    }

    /** Server: a click with a filled (or empty) fluid container; true if it filled the tank. */
    public boolean fillFrom(Player player, InteractionHand hand) {
        IFluidHandler handler = fluidHandler(Direction.UP);
        return handler != null && FluidUtil.interactWithFluidHandler(player, hand, handler);
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Sparks fly off the cutter while it runs; a cooled run (Coolant in the tank) throws frosty puffs instead. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(3) != 0)
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.3;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.3;
        double y = worldPosition.getY() + 0.45;
        if (hasCoolant())
            level.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, Math.cos(angle) * 0.02, 0.03, Math.sin(angle) * 0.02);
        else
            level.addParticle(ParticleTypes.CRIT, x, y, z, Math.cos(angle) * 0.1, 0.05, Math.sin(angle) * 0.1);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack hob = inputInv.getStackInSlot(HOB_SLOT);
        tooltip.add(Component.literal("    ").append(hob.isEmpty()
            ? Component.translatable("createevenmorerecipes.hobber.no_hob").withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.hobber.hob", hob.getHoverName(),
                hob.getMaxDamage() - hob.getDamageValue(), hob.getMaxDamage()).withStyle(ChatFormatting.AQUA)));
        tooltip.add(Component.literal("    ").append(hasCoolant()
            ? Component.translatable("createevenmorerecipes.hobber.cooled", (int) COOLANT_SPEED).withStyle(ChatFormatting.AQUA)
            : Component.translatable("createevenmorerecipes.hobber.uncooled").withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
