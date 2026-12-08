package com.more_recipes.even_more_recipes.frontier.storm;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.frontier.FrontierAdvancements;
import com.more_recipes.even_more_recipes.frontier.api.WeatherableItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Storm Collector. It only charges with a Lightning Rod (any oxidation, waxed or not) standing directly on top.
 * <p>
 * <b>Charge</b> (an int, saved, at most {@value #MAX_CHARGE}): +{@value #STRIKE_CHARGE} each time lightning strikes
 * its rod (the rod's {@code POWERED} going true, read on the collector's own tick: one block state lookup a tick);
 * with the rod open to the sky in rain +{@value #RAIN_CHARGE} a second, in a thunderstorm +{@value #THUNDER_CHARGE}
 * a second; and in a thunderstorm, every {@value #SUMMON_INTERVAL} ticks a {@code 5%} chance that a harmless (visual)
 * bolt strikes the rod: it counts as a strike and sets no fire.
 * <p>
 * <b>Work</b>: one item every {@value #WORK_TICKS} ticks from the input slot to the output slot, for charge: a copper
 * block item becomes its fully unoxidised, unwaxed form ({@value #CLEAN_COST}); a {@link WeatherableItem} loses its
 * oxidation ({@value #CLEAN_COST}); anything else needs a {@code charging} recipe ({@link ChargingRecipe}, its own
 * {@code charge}). It waits for charge and for room in the output slot.
 * <p>
 * The block's {@code CHARGE_LEVEL} (0 to 4) and the comparator signal ({@code charge / 4000 x 15}) follow the charge.
 */
public class StormCollectorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_CHARGE = 4000;
    public static final int STRIKE_CHARGE = 1000;
    public static final int RAIN_CHARGE = 1;
    public static final int THUNDER_CHARGE = 5;
    /** Charge an un-oxidising (a copper block item or a weatherable item) costs. */
    public static final int CLEAN_COST = 100;
    /** Ticks between two items. */
    public static final int WORK_TICKS = 10;
    /** In a thunderstorm, ticks between two rolls of the self-made bolt, and the chance of each. */
    public static final int SUMMON_INTERVAL = 600;
    public static final float SUMMON_CHANCE = 0.05f;
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;

    private final ItemStackHandler inv;
    private final IItemHandler handler;

    private int charge;
    private int lastSignal;
    private int workTimer;
    private boolean dirty;
    /** The rod's POWERED last tick (not saved: the first tick after loading only reads it). */
    private boolean rodPowered;
    private boolean rodKnown;

    public StormCollectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inv = new ItemStackHandler(2) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        handler = new CollectorItems();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Belts and chutes facing the collector insert through the item handler.
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    public IItemHandler itemHandler() {
        return handler;
    }

    public int charge() {
        return charge;
    }

    /** The comparator signal: {@code charge / 4000 x 15}. */
    public int signal() {
        return charge * 15 / MAX_CHARGE;
    }

    /** Takes a slot's whole stack out (for the block's empty-handed click). */
    ItemStack takeStack(int slot) {
        ItemStack stack = inv.getStackInSlot(slot);
        if (stack.isEmpty())
            return ItemStack.EMPTY;
        inv.setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }

    // ---- The rod and the weather ---------------------------------------------------------------------------------

    /** The state of the rod directly above, or null if there is none (it must stand on the collector). */
    @Nullable
    private BlockState rodState() {
        BlockState above = level.getBlockState(worldPosition.above());
        return above.getBlock() instanceof LightningRodBlock && above.getValue(LightningRodBlock.FACING) == Direction.UP
            ? above : null;
    }

    /** True while rain (or snow) falls on the rod's tip. */
    private boolean rainsOnRod() {
        BlockPos tip = worldPosition.above(2);
        return level.isRaining() && level.canSeeSky(tip) && level.isRainingAt(tip);
    }

    private boolean stormsOnRod() {
        return level.isThundering() && rainsOnRod();
    }

    // ---- Charge --------------------------------------------------------------------------------------------------

    private void addCharge(int amount) {
        int next = Math.min(MAX_CHARGE, charge + amount);
        if (next != charge) {
            charge = next;
            dirty = true;
            setChanged();
        }
    }

    /** Takes {@code amount} charge if there is that much (the Storm Engine, Quartz update): true if it did. */
    public boolean drawCharge(int amount) {
        if (amount <= 0 || charge < amount)
            return false;
        spendCharge(amount);
        return true;
    }

    private void spendCharge(int amount) {
        charge -= amount;
        dirty = true;
        setChanged();
    }

    /** CHARGE_LEVEL and the comparator follow the charge. */
    private void syncBlock() {
        int chargeLevel = (charge * 4 + MAX_CHARGE - 1) / MAX_CHARGE;
        BlockState state = getBlockState();
        if (state.getBlock() instanceof StormCollectorBlock && state.getValue(StormCollectorBlock.CHARGE_LEVEL) != chargeLevel)
            level.setBlock(worldPosition, state.setValue(StormCollectorBlock.CHARGE_LEVEL, chargeLevel), Block.UPDATE_ALL);
        int signal = signal();
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        BlockState rod = rodState();
        if (rod != null) {
            boolean powered = rod.getValue(LightningRodBlock.POWERED);
            if (powered && rodKnown && !rodPowered) {
                addCharge(STRIKE_CHARGE);
                level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1f, 1.6f);
                FrontierAdvancements.LIGHTNING_CAUGHT_TRIGGER.get().triggerNear(level, worldPosition);
            }
            rodPowered = powered;
            rodKnown = true;
            // Weather: once a second, staggered by position.
            long time = level.getGameTime();
            if ((time + worldPosition.asLong()) % 20 == 0 && level.isRaining()) {
                if (stormsOnRod()) {
                    addCharge(THUNDER_CHARGE);
                    if ((time + worldPosition.asLong()) % SUMMON_INTERVAL == 0 && level.random.nextFloat() < SUMMON_CHANCE)
                        summonBolt(rod);
                } else if (rainsOnRod()) {
                    addCharge(RAIN_CHARGE);
                }
            }
        } else {
            rodKnown = false;
        }

        if (++workTimer >= WORK_TICKS) {
            workTimer = 0;
            work();
        }
        if (dirty) {
            dirty = false;
            syncBlock();
            sendData();
        }
    }

    /** A harmless bolt on the rod: visual only (no fire, no damage); the rod is powered by hand, so it counts as a strike. */
    private void summonBolt(BlockState rod) {
        if (!(level instanceof ServerLevel server) || !(rod.getBlock() instanceof LightningRodBlock rodBlock))
            return;
        BlockPos rodPos = worldPosition.above();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
        if (bolt == null)
            return;
        bolt.moveTo(Vec3.atBottomCenterOf(rodPos.above()));
        bolt.setVisualOnly(true);
        server.addFreshEntity(bolt);
        rodBlock.onLightningStrike(rod, server, rodPos);
    }

    // ---- Work ----------------------------------------------------------------------------------------------------

    /** What one item turns into, and for how much charge. */
    private record Job(ItemStack result, int cost) {}

    /** The copper block item's fully unoxidised, unwaxed form, or EMPTY if it is neither a copper block nor changes. */
    public static ItemStack cleanedCopper(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem blockItem))
            return ItemStack.EMPTY;
        Block block = blockItem.getBlock();
        Block unwaxed = HoneycombItem.WAX_OFF_BY_BLOCK.get().get(block);
        Block first = WeatheringCopper.getFirst(unwaxed != null ? unwaxed : block);
        return first == block ? ItemStack.EMPTY : new ItemStack(first);
    }

    @Nullable
    private ChargingRecipe recipeFor(ItemStack stack) {
        RecipeHolder<ChargingRecipe> holder = level.getRecipeManager()
            .getRecipeFor(StormCollectors.CHARGING.<SingleRecipeInput, ChargingRecipe>getType(), new SingleRecipeInput(stack), level)
            .orElse(null);
        return holder == null ? null : holder.value();
    }

    @Nullable
    private Job jobFor(ItemStack stack) {
        ItemStack copper = cleanedCopper(stack);
        if (!copper.isEmpty())
            return new Job(copper, CLEAN_COST);
        ItemStack cleaned = WeatherableItem.tryDeoxidise(stack.copyWithCount(1));
        if (cleaned != null && !cleaned.isEmpty())
            return new Job(cleaned, CLEAN_COST);
        ChargingRecipe recipe = recipeFor(stack);
        return recipe == null ? null : new Job(recipe.result(), recipe.charge());
    }

    /** True if the item has any use here (the input slot only takes these). */
    boolean canProcess(ItemStack stack) {
        return level != null && !stack.isEmpty() && jobFor(stack) != null;
    }

    private void work() {
        ItemStack input = inv.getStackInSlot(INPUT);
        if (input.isEmpty() || charge <= 0)
            return;
        Job job = jobFor(input);
        if (job == null || charge < job.cost())
            return;
        ItemStack output = inv.getStackInSlot(OUTPUT);
        ItemStack result = job.result().copy();
        if (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, result)
            || output.getCount() + result.getCount() > output.getMaxStackSize()))
            return;
        spendCharge(job.cost());
        input.shrink(1);
        inv.setStackInSlot(INPUT, input.isEmpty() ? ItemStack.EMPTY : input);
        if (output.isEmpty())
            inv.setStackInSlot(OUTPUT, result);
        else {
            output.grow(result.getCount());
            inv.setStackInSlot(OUTPUT, output);
        }
        level.playSound(null, worldPosition, SoundEvents.COPPER_HIT, SoundSource.BLOCKS, 0.6f, 1.5f);
    }

    // ---- Saving --------------------------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Charge", charge);
        compound.put("Items", inv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        charge = Math.max(0, Math.min(MAX_CHARGE, compound.getInt("Charge")));
        lastSignal = signal();
        inv.deserializeNBT(registries, compound.getCompound("Items"));
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles -------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.storm_collector.charge",
            Component.literal(charge + " / " + MAX_CHARGE).withStyle(ChatFormatting.AQUA)), ChatFormatting.GRAY));
        String weather;
        ChatFormatting colour;
        if (rodState() == null) {
            weather = "no_rod";
            colour = ChatFormatting.RED;
        } else if (stormsOnRod()) {
            weather = "thunder";
            colour = ChatFormatting.GOLD;
        } else if (rainsOnRod()) {
            weather = "rain";
            colour = ChatFormatting.AQUA;
        } else {
            weather = level.isRaining() || level.isThundering() ? "covered" : "clear";
            colour = ChatFormatting.DARK_GRAY;
        }
        tooltip.add(line(Component.translatable("createevenmorerecipes.storm_collector.weather",
            Component.translatable("createevenmorerecipes.storm_collector.weather." + weather).withStyle(colour)),
            ChatFormatting.GRAY));
        ItemStack input = inv.getStackInSlot(INPUT);
        if (!input.isEmpty())
            tooltip.add(line(Component.translatable("createevenmorerecipes.storm_collector.input",
                Component.literal(input.getCount() + "x ").append(input.getHoverName()).withStyle(ChatFormatting.AQUA)),
                ChatFormatting.GRAY));
        ItemStack output = inv.getStackInSlot(OUTPUT);
        if (!output.isEmpty())
            tooltip.add(line(Component.translatable("createevenmorerecipes.storm_collector.output",
                Component.literal(output.getCount() + "x ").append(output.getHoverName()).withStyle(ChatFormatting.AQUA)),
                ChatFormatting.GRAY));
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities --------------------------------------------------------------------------------------------

    /** Slot 0 takes anything the collector can use (no extracting); slot 1 only gives out. */
    private class CollectorItems implements IItemHandler {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != INPUT || !canProcess(stack))
                return stack;
            return inv.insertItem(INPUT, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == OUTPUT ? inv.extractItem(OUTPUT, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == INPUT && canProcess(stack);
        }
    }
}
