package com.more_recipes.even_more_recipes.millworks.kitchen;

import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.boiler.BoilerHeater;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Cooking Range: a Cast Iron stove with 6 cooking slots (every vanilla smoking recipe, in parallel), 6 output
 * slots, a fuel slot and a skillet slot. Plain {@link SmartBlockEntity}, no shaft.
 *
 * <p><b>Heat.</b> The block below is a heat source when {@link BoilerHeater#findHeat} gives more than 0 (Blaze Burner,
 * Coke Firebox, Brazier, Incinerator ...) or it is a lit {@code createevenmorerecipes:vertical_boiler}; with no heat
 * source below the Range burns the fuel in its own slot (one item per burn, only while something is cooking). Looked at
 * every {@link #HEAT_INTERVAL} ticks. <b>Speed.</b> Each slot cooks {@link #COOK_TIME} ticks of progress; progress per
 * tick is 1, x{@link #SKILLET_FACTOR} with a Cast Iron Skillet in the skillet slot and x{@link #SUPERHEAT_FACTOR} more
 * when the heat below is Superheated ({@code findHeat >= 2}).
 *
 * <p>Items go in from the top and the sides (cooking slots and fuel), and out of the bottom (outputs only). Experience is
 * stored like a furnace and given when a player takes outputs by hand (menu or an empty-hand click).
 */
public class CookingRangeBlockEntity extends SmartBlockEntity implements MenuProvider, IHaveGoggleInformation, BuffHeater {

    public static final int COOKING_SLOTS = 6;
    public static final int OUTPUT_SLOTS = 6;
    public static final int FIRST_OUTPUT = COOKING_SLOTS;
    public static final int FUEL_SLOT = COOKING_SLOTS + OUTPUT_SLOTS;
    public static final int SKILLET_SLOT = FUEL_SLOT + 1;
    public static final int SLOTS = SKILLET_SLOT + 1;
    /** Progress one cooking slot needs for one item. */
    public static final int COOK_TIME = 100;
    /** Speed factor of a Cast Iron Skillet in the skillet slot. */
    public static final int SKILLET_FACTOR = 2;
    /** Extra speed factor when the heat below is Superheated. */
    public static final int SUPERHEAT_FACTOR = 2;
    /** Ticks between two looks at the heat below. */
    public static final int HEAT_INTERVAL = 10;

    private static final ResourceLocation SKILLET_ID = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cast_iron_skillet");
    private static final ResourceLocation BOILER_ID = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "vertical_boiler");

    public final ItemStackHandler inv;
    private final int[] progress = new int[COOKING_SLOTS];
    @SuppressWarnings("unchecked")
    private final RecipeHolder<SmokingRecipe>[] recipes = new RecipeHolder[COOKING_SLOTS];
    private final boolean[] recipeStale = new boolean[COOKING_SLOTS];
    private int burnTime;
    private int burnTotal;
    private float experience;
    private boolean externalHeat;
    private boolean superheated;
    private boolean working;
    private boolean dirty;
    private final IItemHandler topHandler = new RangeItems(false);
    private final IItemHandler bottomHandler = new RangeItems(true);

    /** Synced to the menu: highest progress, burn time left, burn total, flags (1 heated from below, 2 skillet, 4 superheated). */
    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> highestProgress();
                case 1 -> burnTime;
                case 2 -> burnTotal;
                case 3 -> (externalHeat ? 1 : 0) | (hasSkillet() ? 2 : 0) | (superheated ? 4 : 0);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 4;
        }
    };

    public CookingRangeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inv = new ItemStackHandler(SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                if (slot < COOKING_SLOTS)
                    recipeStale[slot] = true;
                markDirty();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (slot < COOKING_SLOTS)
                    return smokingRecipe(stack) != null;
                if (slot < FUEL_SLOT)
                    return true; // outputs: the wrappers and the menu decide who may put things there
                if (slot == FUEL_SLOT)
                    return isFuel(stack);
                return isSkillet(stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return slot == SKILLET_SLOT ? 1 : super.getSlotLimit(slot);
            }
        };
        java.util.Arrays.fill(recipeStale, true);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    // ---- Helpers ------------------------------------------------------------------------------------------------

    public static boolean isSkillet(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(SKILLET_ID);
    }

    public static boolean isFuel(ItemStack stack) {
        return !stack.isEmpty() && stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    private @Nullable RecipeHolder<SmokingRecipe> smokingRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        return level.getRecipeManager().getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(stack), level).orElse(null);
    }

    /** True if the stack has a smoking recipe (client side too: recipes are synced). */
    public static boolean isSmokable(net.minecraft.world.level.Level level, ItemStack stack) {
        return !stack.isEmpty() && level.getRecipeManager().getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(stack), level).isPresent();
    }

    public boolean hasSkillet() {
        return isSkillet(inv.getStackInSlot(SKILLET_SLOT));
    }

    private int highestProgress() {
        int best = 0;
        for (int i = 0; i < COOKING_SLOTS; i++)
            if (!inv.getStackInSlot(i).isEmpty())
                best = Math.max(best, progress[i]);
        return best;
    }

    /** Progress per tick of a cooking slot: 1, x2 with the skillet, x2 more when Superheated. */
    public int speed() {
        return (hasSkillet() ? SKILLET_FACTOR : 1) * (superheated ? SUPERHEAT_FACTOR : 1);
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    public IItemHandler handler(@Nullable Direction side) {
        return side == Direction.DOWN ? bottomHandler : topHandler;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<CookingRangeBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.handler(side));
    }

    /** Comparator: how full the output slots are. */
    public int outputSignal() {
        float fill = 0;
        boolean any = false;
        for (int i = FIRST_OUTPUT; i < FIRST_OUTPUT + OUTPUT_SLOTS; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            any = true;
            fill += (float) stack.getCount() / Math.min(inv.getSlotLimit(i), stack.getMaxStackSize());
        }
        return Mth.floor(fill / OUTPUT_SLOTS * 14) + (any ? 1 : 0);
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    private void scanHeat() {
        BlockPos below = worldPosition.below();
        BlockState state = level.getBlockState(below);
        float heat = BoilerHeater.findHeat(level, below, state);
        boolean heated = heat > 0;
        Block boiler = BuiltInRegistries.BLOCK.get(BOILER_ID);
        if (!heated && boiler != Blocks.AIR && state.is(boiler) && state.hasProperty(BlockStateProperties.LIT)
            && state.getValue(BlockStateProperties.LIT))
            heated = true;
        boolean hot = heat >= 2;
        if (heated != externalHeat || hot != superheated) {
            externalHeat = heated;
            superheated = hot;
            markDirty();
        }
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if ((level.getGameTime() + worldPosition.hashCode()) % HEAT_INTERVAL == 0)
            scanHeat();

        boolean anyWork = false;
        for (int i = 0; i < COOKING_SLOTS; i++)
            if (!inv.getStackInSlot(i).isEmpty())
                anyWork = true;

        // Fuel burns only when it is the heat source and something is cooking.
        if (burnTime > 0) {
            if (MachineBuffs.burnStep(this)) // Maintenance Fuel Economy
                burnTime--;
            if (burnTime == 0)
                markDirty();
        }
        boolean burning = burnTime > 0;
        if (anyWork && !externalHeat && !burning) {
            ItemStack fuel = inv.getStackInSlot(FUEL_SLOT);
            int ticks = fuel.isEmpty() ? 0 : fuel.getBurnTime(RecipeType.SMELTING);
            if (ticks > 0) {
                ItemStack remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                inv.setStackInSlot(FUEL_SLOT, fuel.isEmpty() ? remainder : fuel);
                burnTime = burnTotal = ticks;
                burning = true;
                markDirty();
            }
        }
        boolean hot = externalHeat || burning;

        boolean cooked = false;
        if (anyWork && hot) {
            int speed = speed();
            for (int i = 0; i < COOKING_SLOTS; i++)
                cooked |= cookSlot(i, speed);
        } else if (anyWork) {
            // No heat: the food cools slowly instead of keeping its progress for ever.
            for (int i = 0; i < COOKING_SLOTS; i++)
                if (progress[i] > 0)
                    progress[i] = Math.max(0, progress[i] - 2);
        }
        boolean nowWorking = hot && anyWork;
        if (nowWorking != working) {
            working = nowWorking;
            if (getBlockState().hasProperty(CookingRangeBlock.LIT) && getBlockState().getValue(CookingRangeBlock.LIT) != working)
                level.setBlock(worldPosition, getBlockState().setValue(CookingRangeBlock.LIT, working), 3);
        }
        if (cooked)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /** Advances one cooking slot; true if an item finished. */
    private boolean cookSlot(int slot, int speed) {
        ItemStack input = inv.getStackInSlot(slot);
        if (input.isEmpty()) {
            progress[slot] = 0;
            return false;
        }
        if (recipeStale[slot]) {
            recipeStale[slot] = false;
            recipes[slot] = smokingRecipe(input);
        }
        RecipeHolder<SmokingRecipe> recipe = recipes[slot];
        if (recipe == null) {
            progress[slot] = 0;
            return false;
        }
        ItemStack result = recipe.value().assemble(new SingleRecipeInput(input), level.registryAccess());
        if (!outputFits(result)) {
            progress[slot] = Math.min(progress[slot], COOK_TIME);
            return false;
        }
        progress[slot] += speed;
        if (progress[slot] < COOK_TIME) {
            if (level.getGameTime() % 10 == 0)
                dirty = true;
            return false;
        }
        progress[slot] = 0;
        for (int i = FIRST_OUTPUT; i < FIRST_OUTPUT + OUTPUT_SLOTS && !result.isEmpty(); i++)
            result = inv.insertItem(i, result, false);
        input.shrink(1);
        inv.setStackInSlot(slot, input);
        experience += recipe.value().getExperience();
        markDirty();
        return true;
    }

    private boolean outputFits(ItemStack result) {
        ItemStack left = result.copy();
        for (int i = FIRST_OUTPUT; i < FIRST_OUTPUT + OUTPUT_SLOTS && !left.isEmpty(); i++)
            left = inv.insertItem(i, left, true);
        return left.isEmpty();
    }

    // ---- Taking outputs -----------------------------------------------------------------------------------------

    /** True if any output slot holds something. */
    public boolean hasOutputs() {
        for (int i = FIRST_OUTPUT; i < FIRST_OUTPUT + OUTPUT_SLOTS; i++)
            if (!inv.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    /** Moves every output into the player's inventory and pays out the stored experience. */
    public void takeOutputs(Player player) {
        for (int i = FIRST_OUTPUT; i < FIRST_OUTPUT + OUTPUT_SLOTS; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            player.getInventory().placeItemBackInInventory(stack.copy());
            inv.setStackInSlot(i, ItemStack.EMPTY);
        }
        giveExperience(player);
    }

    /** Pays out the stored experience as orbs at the player (fractions are rolled, as a furnace does). */
    public void giveExperience(Player player) {
        if (experience <= 0 || !(level instanceof ServerLevel server))
            return;
        int whole = Mth.floor(experience);
        float fraction = experience - whole;
        if (fraction > 0 && Math.random() < fraction)
            whole++;
        experience = 0;
        markDirty();
        if (whole > 0)
            ExperienceOrb.award(server, player.position(), whole);
    }

    /** Tries to put a held stack into a cooking slot, the fuel slot or the skillet slot; returns what is left. */
    public ItemStack insertHeld(ItemStack held) {
        ItemStack left = held.copy();
        if (isSkillet(left))
            left = inv.insertItem(SKILLET_SLOT, left, false);
        if (!left.isEmpty() && smokingRecipe(left) != null)
            for (int i = 0; i < COOKING_SLOTS && !left.isEmpty(); i++)
                left = inv.insertItem(i, left, false);
        if (!left.isEmpty() && isFuel(left))
            left = inv.insertItem(FUEL_SLOT, left, false);
        return left;
    }

    // ---- Menu ---------------------------------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CookingRangeMenu(id, inventory, this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inv);
        if (level instanceof ServerLevel server && experience >= 1)
            ExperienceOrb.award(server, Vec3.atCenterOf(worldPosition), Mth.floor(experience));
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Items", inv.serializeNBT(registries));
        compound.putIntArray("Progress", progress);
        compound.putInt("BurnTime", burnTime);
        compound.putInt("BurnTotal", burnTotal);
        compound.putFloat("Experience", experience);
        compound.putBoolean("ExternalHeat", externalHeat);
        compound.putBoolean("Superheated", superheated);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, compound.getCompound("Items"));
        for (int slot = 0; slot < inv.getSlots(); slot++)
            inv.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
        int[] loaded = compound.getIntArray("Progress");
        for (int i = 0; i < COOKING_SLOTS; i++)
            progress[i] = i < loaded.length ? loaded[i] : 0;
        burnTime = compound.getInt("BurnTime");
        burnTotal = compound.getInt("BurnTotal");
        experience = compound.getFloat("Experience");
        externalHeat = compound.getBoolean("ExternalHeat");
        superheated = compound.getBoolean("Superheated");
        java.util.Arrays.fill(recipeStale, true);
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String heat = superheated ? "superheated" : externalHeat ? "below" : burnTime > 0 ? "fuel" : "none";
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.cooking_range.heat",
            Component.translatable("createevenmorerecipes.millworks.cooking_range.heat." + heat)))
            .withStyle(heat.equals("none") ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.millworks.cooking_range.speed",
            speed())).withStyle(ChatFormatting.GREEN));
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Top and sides: cooking slots and the fuel slot in (nothing out); bottom: the outputs out (nothing in). */
    private class RangeItems implements IItemHandler {

        private final boolean bottom;

        RangeItems(boolean bottom) {
            this.bottom = bottom;
        }

        private int real(int slot) {
            return bottom ? FIRST_OUTPUT + slot : slot == COOKING_SLOTS ? FUEL_SLOT : slot;
        }

        @Override
        public int getSlots() {
            return bottom ? OUTPUT_SLOTS : COOKING_SLOTS + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inv.getStackInSlot(real(slot));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return bottom ? stack : inv.insertItem(real(slot), stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!bottom)
                return ItemStack.EMPTY;
            ItemStack out = inv.extractItem(real(slot), amount, simulate);
            if (!out.isEmpty() && !simulate && level != null)
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inv.getSlotLimit(real(slot));
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !bottom && inv.isItemValid(real(slot), stack);
        }
    }
}
