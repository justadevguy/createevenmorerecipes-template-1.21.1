package com.more_recipes.even_more_recipes.workshop.sifter;

import com.more_recipes.even_more_recipes.fluids.settling.SettlingTankBlockEntity;
import com.more_recipes.even_more_recipes.fluidindustry.plumbing.BronzePlumbing;
import com.more_recipes.even_more_recipes.hardware.upgrade.CrystalEffect;
import com.more_recipes.even_more_recipes.hardware.HardwareRepairs;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeItem;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshFrameItem;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshPatchKitItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.sifter.SiftingParams.TagResult;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshCoatings;
import com.more_recipes.even_more_recipes.workshop.meshes.MeshRackBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Kinetic Sifter: shakes dirt, gravel, sand and soul sand through a mesh. Input slot 0 takes the material (one is
 * used per run), slot 1 (limit 1) the mesh. The mesh is not consumed: every run wears it by 1 durability, and a mesh
 * that reaches 0 breaks. Which recipe runs depends on the material AND the mesh (better meshes are faster and luckier,
 * see {@code tools/workshop/gen_sifter_recipes.py}). The Compressed Sifter does up to 16 runs per cycle, each wearing
 * the mesh. Everything else is the Workshop machine base.
 * <p>
 * <b>Wet sifting</b>: the Sifter has an input tank (4000 mB, Compressed 32000). A sifting recipe may have one fluid
 * ingredient (e.g. 100 mB water) that every run drains. When a wet and a dry recipe both match the same material and
 * mesh, the wet one wins ({@link #recipes()} lists wet recipes first and the machine re-checks the best recipe whenever
 * an input changes); when the tank holds too little, the dry recipe runs. {@code tag_results} are rolled after the normal
 * results, each resolved to one item by {@link SiftingRecipe#resolveTag}.
 */
public class SifterBlockEntity extends WorkshopMachineBlockEntity<SiftingRecipe> {

    /** Stress per RPM; the Compressed sifter has 8x. */
    public static final double STRESS_IMPACT = 4;
    public static final int MATERIAL_SLOT = 0;
    public static final int MESH_SLOT = 1;
    /** The Auto-Mender's repair parts (only takes them while one is fitted). */
    public static final int WIRE_SLOT = 2;
    /** Share of the maximum durability one part restores with an Auto-Mender, as at the Trip Anvil. */
    public static final float MEND_SHARE = 0.25f;
    /** Wet sifting tank, in mB. */
    public static final int TANK_CAPACITY = 4000;
    public static final MachineLayout LAYOUT = MachineLayout.items(3, 12).withInputTank(TANK_CAPACITY);
    /** 24 output slots, a 32000 mB tank, up to 16 runs per cycle (and, from the flag, 2x speed). */
    public static final MachineLayout COMPRESSED_LAYOUT = LAYOUT.compressed();

    public SifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        this(type, pos, state, compressed, compressed ? COMPRESSED_LAYOUT : LAYOUT);
    }

    protected SifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed, MachineLayout layout) {
        super(type, pos, state, compressed, layout);
    }

    private static final int[] ONE_DECK = {MESH_SLOT};

    /** The mesh slots, top deck first. */
    protected int[] decks() {
        return ONE_DECK;
    }

    /** The slot of the mesh a run of this recipe goes through, or -1 when no fitted mesh takes it. */
    protected int meshFor(SiftingRecipe recipe) {
        return recipe.mesh().test(inputInv.getStackInSlot(MESH_SLOT)) ? MESH_SLOT : -1;
    }

    private boolean isDeck(int slot) {
        for (int deck : decks())
            if (deck == slot)
                return true;
        return false;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Sifters.SIFTING;
    }

    // ---- Matching and wear --------------------------------------------------------------------------------------

    @Override
    protected boolean matches(SiftingRecipe recipe) {
        ItemStack material = inputInv.getStackInSlot(MATERIAL_SLOT);
        if (material.isEmpty() || !recipe.usesMaterial(material) || meshFor(recipe) < 0)
            return false;
        if (!recipe.isWet())
            return true;
        // Enough fluid for one run (the sized ingredient tests the amount too).
        return inputTank != null && recipe.getFluidIngredients().get(0).test(inputTank.getFluid());
    }

    /** One run: 1 material (and the recipe's fluid, if wet), and the mesh loses 1 durability (it breaks at 0). No crafting remainders. */
    @Override
    protected List<ItemStack> consume(SiftingRecipe recipe) {
        goldThisCycle |= lastRollHadGold;
        int deck = meshFor(recipe);
        inputInv.extractItem(MATERIAL_SLOT, 1, false);
        meter.add(level.getGameTime(), lastNuggets);
        if (recipe.isWet() && inputTank != null)
            inputTank.drain(recipe.getFluidIngredients().get(0).amount(), IFluidHandler.FluidAction.EXECUTE);
        wearMesh(deck);
        return List.of();
    }

    /** Advancement bookkeeping: the last rolled run had a gold nugget; a run of the current cycle that was consumed had one. */
    private boolean lastRollHadGold, goldThisCycle;
    private int lastNuggets;
    private final YieldMeter meter = new YieldMeter();
    /** Items sifted and metal nuggets found in the last minute, synced for the goggles. */
    private int siftedPerMinute, nuggetsPerMinute;

    public int nuggetsPerMinute() {
        return nuggetsPerMinute;
    }

    public int siftedPerMinute() {
        return siftedPerMinute;
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (clientPacket) {
            compound.putInt("SiftedPerMinute", siftedPerMinute);
            compound.putInt("NuggetsPerMinute", nuggetsPerMinute);
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            siftedPerMinute = compound.getInt("SiftedPerMinute");
            nuggetsPerMinute = compound.getInt("NuggetsPerMinute");
        }
    }

    /** The normal results plus the tag results (each rolled, then resolved to one item of its tag; an empty tag gives nothing). */
    @Override
    protected List<ItemStack> rollItemResults(SiftingRecipe recipe) {
        List<ItemStack> results;
        if (MeshCoatings.has(inputInv.getStackInSlot(Math.max(MESH_SLOT, meshFor(recipe))), MeshCoatings.GILDED)) {
            List<ProcessingOutput> outputs = recipe.getRollableResults();
            float factor = MachineBuffs.hasMetalOutput(outputs) ? 1 : chanceFactor();
            if (factor > 1)
                outputs = MachineBuffs.boostChances(outputs, factor);
            results = new ArrayList<>(recipe.rollResults(MeshCoatings.gild(outputs), level.random));
        } else
            results = new ArrayList<>(super.rollItemResults(recipe));
        lastRollHadGold = false;
        lastNuggets = 0;
        results.addAll(MeshCoatings.rollTags(recipe, level.random));
        for (ItemStack result : results) {
            if (result.is(Items.GOLD_NUGGET))
                lastRollHadGold = true;
            if (isMetal(result))
                lastNuggets += result.getCount();
        }
        return results;
    }

    // ---- Recipe priority ----------------------------------------------------------------------------------------

    private List<RecipeHolder<SiftingRecipe>> sortedRecipes = List.of();
    private long sortedAt = Long.MIN_VALUE;

    /** Wet recipes before dry ones (the sort is stable), so a wet recipe wins whenever it matches. Refreshed every second. */
    @Override
    protected List<RecipeHolder<SiftingRecipe>> recipes() {
        long now = level.getGameTime();
        if (sortedAt == Long.MIN_VALUE || now < sortedAt || now - sortedAt >= 20) {
            List<RecipeHolder<SiftingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort((a, b) -> Boolean.compare(b.value().isWet(), a.value().isWet()));
            sortedRecipes = all;
            sortedAt = now;
        }
        return sortedRecipes;
    }

    @Override
    protected boolean rechecksOnInputChange() {
        return true;
    }

    @Override
    protected List<ItemStack> remainders(SiftingRecipe recipe) {
        return List.of();
    }

    private void wearMesh(int deck) {
        if (deck < 0)
            return;
        ItemStack worn = inputInv.getStackInSlot(deck).copy();
        if (worn.isEmpty() || !(level instanceof ServerLevel server))
            return;
        if (MachineBuffs.wearDamage(this, 1, level.random) <= 0)
            return; // Maintenance Cutting Fluid
        if (level.random.nextFloat() < oilSkip())
            return;
        Item kind = worn.getItem();
        boolean broke = MeshCoatings.wear(worn, server);
        if (broke)
            dropFrame(kind);
        if (broke)
            worn = MeshRackBlockEntity.takeSpare(level, worldPosition, kind); // an adjacent Mesh Rack refits it
        inputInv.setStackInSlot(deck, worn);
        if (broke)
            machineSound(SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8f, 1f);
    }

    private void dropFrame(Item mesh) {
        ItemStack rest = ItemHandlerHelper.insertItemStacked(outputInv, MeshFrameItem.of(mesh), false);
        if (!rest.isEmpty())
            Block.popResource(level, worldPosition.above(), rest);
    }

    /** Share of wear a fitted Mesh Oiler skips while the sifter is lubricated; better oils skip more. */
    private float oilSkip() {
        if (!upgrades.has(MachineUpgradeItem.Kind.OILER))
            return 0;
        Lubricant lubricant = Lubrications.active(this);
        return lubricant == null ? 0 : Math.min(0.75f, lubricant.speed() - 0.85f);
    }

    /** Auto-Mender: spends one repair part once a whole part's worth of wear has built up. */
    private void mend() {
        ItemStack part = inputInv.getStackInSlot(WIRE_SLOT);
        for (int deck : decks()) {
            ItemStack mesh = inputInv.getStackInSlot(deck);
            if (mesh.isEmpty() || part.isEmpty() || !HardwareRepairs.isRepairMaterial(mesh, part))
                continue;
            int share = (int) Math.ceil(mesh.getMaxDamage() * MEND_SHARE);
            if (mesh.getDamageValue() < share)
                continue;
            ItemStack mended = mesh.copy();
            mended.setDamageValue(mesh.getDamageValue() - share);
            inputInv.extractItem(WIRE_SLOT, 1, false);
            inputInv.setStackInSlot(deck, mended);
            machineSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.BLOCKS, 0.6f, 1.4f);
            return;
        }
    }

    private int lastAlarm = -1;

    /** Comparator: how worn the mesh is (0 new to 14 about to break, 15 no mesh). A Signal Tuning Crystal wins. */
    @Override
    public int comparatorSignal() {
        if (upgrades.hasEffect(CrystalEffect.SIGNAL))
            return super.comparatorSignal();
        ItemStack mesh = mostWorn();
        return mesh.isEmpty() ? 15 : Math.min(14, mesh.getDamageValue() * 15 / Math.max(1, mesh.getMaxDamage()));
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (upgrades.has(MachineUpgradeItem.Kind.MENDER))
            mend();
        int sifted = meter.items(level.getGameTime()), nuggets = meter.nuggets(level.getGameTime());
        if (sifted != siftedPerMinute || nuggets != nuggetsPerMinute) {
            siftedPerMinute = sifted;
            nuggetsPerMinute = nuggets;
            sendData();
        }
        int alarm = comparatorSignal();
        if (alarm != lastAlarm) {
            lastAlarm = alarm;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected int inputSlotLimit(int slot) {
        return isDeck(slot) ? 1 : 64;
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        if (slot == WIRE_SLOT)
            return upgrades.has(MachineUpgradeItem.Kind.MENDER) && isRepairPart(stack);
        for (RecipeHolder<SiftingRecipe> holder : recipes()) {
            SiftingRecipe recipe = holder.value();
            if (isDeck(slot) ? recipe.mesh().test(stack) : recipe.usesMaterial(stack))
                return true;
        }
        return false;
    }

    @Override
    protected void onRunsCompleted(SiftingRecipe recipe, int runs) {
        if (goldThisCycle)
            Sifters.SIFTED_GOLD_TRIGGER.get().triggerNear(level, worldPosition);
        goldThisCycle = false;
        if (recipe.isWet())
            (usesLava(recipe) ? Sifters.HOT_WASH_TRIGGER : Sifters.WET_SIFTING_TRIGGER).get().triggerNear(level, worldPosition);
        if (recipe.isWet() && !usesLava(recipe))
            recoverWash(WASH_RETURN * runs);
        if (level != null)
            machineSound(SoundEvents.GRAVEL_STEP, SoundSource.BLOCKS, 0.5f, 0.9f + level.random.nextFloat() * 0.3f);
    }

    /** Silt Water a water run sends to a touching Settling Tank, in mB (the run used 100). */
    public static final int WASH_RETURN = 75;

    private void recoverWash(int amount) {
        if (level == null)
            return;
        for (Direction side : Direction.values()) {
            if (amount <= 0 || !(level.getBlockEntity(worldPosition.relative(side)) instanceof SettlingTankBlockEntity tank))
                continue;
            amount -= tank.fluidHandler().fill(new FluidStack(BronzePlumbing.SILT_WATER.source().get(), amount),
                IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** True if this item repairs some mesh. */
    private static boolean isRepairPart(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return HardwareRepairs.all().entrySet().stream()
            .anyMatch(entry -> entry.getKey().getPath().endsWith("_mesh") && entry.getValue().equals(id));
    }

    /** Server: a click with a Mesh Patch Kit repairs the fitted mesh. */
    public boolean patch(Player player, ItemStack kit, MeshPatchKitItem item) {
        int slot = mostWornSlot();
        ItemStack mesh = inputInv.getStackInSlot(slot).copy();
        if (!item.patch(player, kit, mesh))
            return false;
        inputInv.setStackInSlot(slot, mesh);
        notifyUpdate();
        return true;
    }

    private int mostWornSlot() {
        int worst = MESH_SLOT;
        float most = -1;
        for (int deck : decks()) {
            ItemStack mesh = inputInv.getStackInSlot(deck);
            float worn = mesh.isEmpty() ? -1 : (float) mesh.getDamageValue() / Math.max(1, mesh.getMaxDamage());
            if (worn > most) {
                most = worn;
                worst = deck;
            }
        }
        return worst;
    }

    private ItemStack mostWorn() {
        return inputInv.getStackInSlot(mostWornSlot());
    }

    /**
     * The Mesh Changer's work: a nearly worn mesh is swapped for a fresher one of the same kind, and when no fitted mesh
     * sifts the waiting material, one that does goes on the top deck.
     */
    public void changeMeshes(ItemStackHandler spares) {
        for (int deck : decks()) {
            ItemStack mesh = inputInv.getStackInSlot(deck);
            if (mesh.isEmpty() || mesh.getMaxDamage() - mesh.getDamageValue() > mesh.getMaxDamage() / 10)
                continue;
            for (int slot = 0; slot < spares.getSlots(); slot++) {
                ItemStack spare = spares.getStackInSlot(slot);
                if (spare.is(mesh.getItem()) && spare.getDamageValue() < mesh.getDamageValue()) {
                    swap(deck, spares, slot);
                    return;
                }
            }
        }
        ItemStack material = inputInv.getStackInSlot(MATERIAL_SLOT);
        if (material.isEmpty())
            return;
        for (int deck : decks())
            if (sifts(inputInv.getStackInSlot(deck), material))
                return;
        for (int slot = 0; slot < spares.getSlots(); slot++)
            if (sifts(spares.getStackInSlot(slot), material)) {
                swap(decks()[0], spares, slot);
                return;
            }
    }

    private void swap(int deck, ItemStackHandler spares, int slot) {
        ItemStack old = inputInv.getStackInSlot(deck).copy();
        inputInv.setStackInSlot(deck, spares.getStackInSlot(slot).copy());
        spares.setStackInSlot(slot, old);
        machineSound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.BLOCKS, 0.6f, 1.2f);
        notifyUpdate();
    }

    private boolean sifts(ItemStack mesh, ItemStack material) {
        if (mesh.isEmpty())
            return false;
        for (RecipeHolder<SiftingRecipe> holder : recipes())
            if (holder.value().usesMaterial(material) && holder.value().mesh().test(mesh))
                return true;
        return false;
    }

    public boolean accepts(ItemStack stack) {
        return canInsert(MATERIAL_SLOT, stack) || canInsert(MESH_SLOT, stack) || canInsert(WIRE_SLOT, stack);
    }

    public boolean hasMesh() {
        for (int deck : decks())
            if (!inputInv.getStackInSlot(deck).isEmpty())
                return true;
        return false;
    }

    /** Takes the lowest fitted mesh out. */
    public void giveMeshTo(Player player) {
        for (int i = decks().length - 1; i >= 0; i--) {
            ItemStack mesh = inputInv.getStackInSlot(decks()[i]).copy();
            if (mesh.isEmpty())
                continue;
            inputInv.setStackInSlot(decks()[i], ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(mesh);
            notifyUpdate();
            return;
        }
    }

    /** Right click: a mesh goes on the first empty deck (else swaps with the top one), a material goes in its slot. */
    public void insertFrom(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (canInsert(MESH_SLOT, held)) {
            int slot = MESH_SLOT;
            for (int deck : decks())
                if (inputInv.getStackInSlot(deck).isEmpty()) {
                    slot = deck;
                    break;
                }
            ItemStack old = inputInv.getStackInSlot(slot).copy();
            inputInv.setStackInSlot(slot, held.copyWithCount(1));
            if (!player.isCreative())
                held.shrink(1);
            if (!old.isEmpty())
                player.getInventory().placeItemBackInInventory(old);
        } else if (canInsert(MATERIAL_SLOT, held)) {
            ItemStack rest = inputInv.insertItem(MATERIAL_SLOT, held.copy(), false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
        } else if (canInsert(WIRE_SLOT, held)) {
            ItemStack rest = inputInv.insertItem(WIRE_SLOT, held.copy(), false);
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

    /** Crumbs of the material fly up from the sieve while it shakes; a wet run (water in the tank) also splashes, a hot wash (lava) throws embers. */
    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null)
            return;
        RandomSource random = level.random;
        if (random.nextInt(compressed ? 2 : 4) != 0)
            return;
        boolean lava = isRunningHot();
        if (lava) {
            // Hot wash: embers and the odd lava pop instead of the splash.
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = random.nextDouble() * 0.35;
            double x = worldPosition.getX() + 0.5 + Math.cos(angle) * radius;
            double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * radius;
            int roll = random.nextInt(6);
            if (roll == 0)
                level.addParticle(ParticleTypes.LAVA, x, worldPosition.getY() + 0.7, z, 0, 0, 0);
            else if (roll < 3)
                level.addParticle(ParticleTypes.FALLING_LAVA, x, worldPosition.getY() + 0.7, z, 0, 0, 0);
            else
                level.addParticle(ParticleTypes.SMOKE, x, worldPosition.getY() + 0.7, z, 0, 0.03, 0);
        } else if (isRunningWet()) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = random.nextDouble() * 0.35;
            level.addParticle(random.nextBoolean() ? ParticleTypes.SPLASH : ParticleTypes.FALLING_WATER,
                worldPosition.getX() + 0.5 + Math.cos(angle) * radius, worldPosition.getY() + 0.7,
                worldPosition.getZ() + 0.5 + Math.sin(angle) * radius, 0, 0.02, 0);
        }
        if (!(inputInv.getStackInSlot(MATERIAL_SLOT).getItem() instanceof BlockItem block))
            return;
        double angle = random.nextDouble() * Math.PI * 2;
        double radius = random.nextDouble() * 0.3;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, block.getBlock().defaultBlockState()),
            worldPosition.getX() + 0.5 + Math.cos(angle) * radius, worldPosition.getY() + 0.62,
            worldPosition.getZ() + 0.5 + Math.sin(angle) * radius, 0, 0.05, 0);
    }

    /** The wet recipe that would run now (the tank holds enough for it), or null; the tank and inputs are synced to the client. */
    private SiftingRecipe runningWetRecipe() {
        if (inputTank == null || inputTank.isEmpty())
            return null;
        for (RecipeHolder<SiftingRecipe> holder : recipes())
            if (holder.value().isWet() && matches(holder.value()))
                return holder.value();
        return null;
    }

    /** Client: a wet recipe of the current material and mesh can run on the tank's fluid. */
    private boolean isRunningWet() {
        return runningWetRecipe() != null;
    }

    /** Client: the running wet recipe washes with lava (the hot wash). */
    private boolean isRunningHot() {
        SiftingRecipe recipe = runningWetRecipe();
        return recipe != null && usesLava(recipe);
    }

    /** True if the recipe's fluid ingredient is lava (the Blazesteel Mesh hot wash); water recipes keep the plain wet sifting. */
    static boolean usesLava(SiftingRecipe recipe) {
        return recipe.isWet() && recipe.getFluidIngredients().get(0).ingredient().test(new FluidStack(Fluids.LAVA, 1000));
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        for (int deck : decks()) {
            ItemStack mesh = inputInv.getStackInSlot(deck);
            tooltip.add(Component.literal("    ").append(mesh.isEmpty()
                ? Component.translatable("createevenmorerecipes.sifter.no_mesh").withStyle(ChatFormatting.GOLD)
                : Component.translatable("createevenmorerecipes.sifter.mesh", mesh.getHoverName(),
                    mesh.getMaxDamage() - mesh.getDamageValue(), mesh.getMaxDamage()).withStyle(ChatFormatting.AQUA)));
        }
        if (siftedPerMinute > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.sifter.yield",
                siftedPerMinute, nuggetsPerMinute).withStyle(ChatFormatting.GRAY)));
        ItemStack part = inputInv.getStackInSlot(WIRE_SLOT);
        if (!part.isEmpty())
            tooltip.add(Component.literal("    ").append(part.getHoverName()).append(" x" + part.getCount())
                .withStyle(ChatFormatting.GRAY));
        return true;
    }
}
