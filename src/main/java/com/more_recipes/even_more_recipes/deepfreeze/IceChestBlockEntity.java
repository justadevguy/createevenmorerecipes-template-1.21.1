package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.util.InsertOnlyItemHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Ice Chest's slots and burn. {@value #SLOTS} slots take {@link #FUELS}; while a neighbouring {@code ColdDemander} (or one
 * next to a Cold Manifold that carries the chest's cold) asks for cold the chest can give, the burning item runs down one
 * tick per tick, and when it is spent the best item in the slots is eaten next (a started item always finishes first).
 * The {@code cold} state is the level of the burning item, or of the best item in the slots while nothing burns. Nothing
 * comes out (no water, no residue) and hoppers can only insert. Lazy: the demand is looked up every {@value #CHECK} ticks.
 */
public class IceChestBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {
    public static final int SLOTS = 6;
    public static final int CHECK = 5;

    /** One fuel: the item, the level it gives and the ticks one item lasts while the chest works. */
    public record Fuel(Supplier<Item> item, ColdLevel level, int ticks) {}

    public static final List<Fuel> FUELS = List.of(
        new Fuel(() -> Items.ICE, ColdLevel.CHILLED, 1200),
        new Fuel(() -> Items.PACKED_ICE, ColdLevel.CHILLED, 4800),
        new Fuel(() -> Items.BLUE_ICE, ColdLevel.CHILLED, 12000),
        new Fuel(() -> ExpansionItems.DRY_ICE.get(), ColdLevel.FROZEN, 3600));

    public final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return fuelOf(stack) != null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            changed = true;
            setChanged();
        }
    };
    /** Hoppers and pipes put fuel in; nothing comes out by automation (a player empties it with a click). */
    private final IItemHandler insertOnly = new InsertOnlyItemHandler(inventory);

    private boolean changed = true;
    private int checkCooldown;
    private boolean demanded;
    private int burnTicks;
    private ColdLevel burnLevel = ColdLevel.NONE;

    public IceChestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IItemHandler itemHandler() {
        return insertOnly;
    }

    public static @Nullable Fuel fuelOf(ItemStack stack) {
        if (stack.isEmpty())
            return null;
        for (Fuel fuel : FUELS)
            if (stack.is(fuel.item().get()))
                return fuel;
        return null;
    }

    /** The cold the chest gives now: the burning item's level, or the best item in the slots. */
    public ColdLevel coldLevel() {
        return burnTicks > 0 ? burnLevel : bestStored();
    }

    private ColdLevel bestStored() {
        ColdLevel best = ColdLevel.NONE;
        for (int slot = 0; slot < SLOTS; slot++) {
            Fuel fuel = fuelOf(inventory.getStackInSlot(slot));
            if (fuel != null && fuel.level().ordinal() > best.ordinal())
                best = fuel.level();
        }
        return best;
    }

    public int burnSeconds() {
        return burnTicks / 20;
    }

    public int itemCount() {
        int count = 0;
        for (int slot = 0; slot < SLOTS; slot++)
            count += inventory.getStackInSlot(slot).getCount();
        return count;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (checkCooldown-- <= 0 || changed) {
            checkCooldown = CHECK - 1;
            if (changed)
                sendData(); // the goggles count the items
            changed = false;
            ColdLevel mine = coldLevel();
            demanded = mine != ColdLevel.NONE && ColdNetwork.demanded(level, worldPosition, mine);
        }
        if (demanded) {
            if (burnTicks <= 0)
                startNext();
            if (burnTicks > 0) {
                if (--burnTicks == 0)
                    changed = true; // the next check shows the level of what is left
                if (burnTicks % 20 == 0) {
                    setChanged(); // the burn is saved
                    sendData(); // and the goggles count it down
                }
            }
        }
        setCold(coldLevel());
    }

    /** Eats one item of the best level in the slots (the longest lasting first among equals). */
    private void startNext() {
        int bestSlot = -1;
        Fuel best = null;
        for (int slot = 0; slot < SLOTS; slot++) {
            Fuel fuel = fuelOf(inventory.getStackInSlot(slot));
            if (fuel == null)
                continue;
            if (best == null || fuel.level().ordinal() > best.level().ordinal()
                || (fuel.level() == best.level() && fuel.ticks() > best.ticks())) {
                best = fuel;
                bestSlot = slot;
            }
        }
        if (best == null)
            return;
        inventory.extractItem(bestSlot, 1, false);
        burnTicks = best.ticks();
        burnLevel = best.level();
        sendData();
    }

    private void setCold(ColdLevel cold) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof IceChestBlock) || state.getValue(IceChestBlock.COLD) == cold)
            return;
        level.setBlock(worldPosition, state.setValue(IceChestBlock.COLD, cold), 3);
    }

    /** Puts the held stack into the slots (what fits). */
    public void load(Player player, ItemStack held) {
        ItemStack rest = held.copy();
        for (int slot = 0; slot < SLOTS && !rest.isEmpty(); slot++)
            rest = inventory.insertItem(slot, rest, false);
        if (rest.getCount() != held.getCount() && !player.getAbilities().instabuild)
            held.setCount(rest.getCount());
    }

    /** Gives everything in the slots to the player. */
    public void giveBack(Player player) {
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = inventory.extractItem(slot, inventory.getStackInSlot(slot).getCount(), false);
            if (!stack.isEmpty())
                player.getInventory().placeItemBackInInventory(stack);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int slot = 0; slot < SLOTS; slot++)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), inventory.getStackInSlot(slot));
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Inventory", inventory.serializeNBT(registries));
        compound.putInt("BurnTicks", burnTicks);
        compound.putInt("BurnLevel", burnLevel.ordinal());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        burnTicks = compound.getInt("BurnTicks");
        burnLevel = ColdLevel.byOrdinal(compound.getInt("BurnLevel"));
        changed = true;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.ice_chest")));
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.cold_plate.cold",
                Component.translatable("createevenmorerecipes.cold." + getBlockState().getValue(IceChestBlock.COLD).key()))
                .withStyle(ChatFormatting.AQUA))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.ice_chest.burn", burnSeconds()).withStyle(ChatFormatting.GRAY))
            .forGoggles(tooltip, 1);
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.ice_chest.items", itemCount()).withStyle(ChatFormatting.GRAY))
            .forGoggles(tooltip, 1);
        return true;
    }
}
