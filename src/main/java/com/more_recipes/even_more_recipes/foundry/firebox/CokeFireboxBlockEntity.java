package com.more_recipes.even_more_recipes.foundry.firebox;

import com.more_recipes.even_more_recipes.maintenance.BuffHeater;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.List;

import com.more_recipes.even_more_recipes.foundry.FoundryAdvancements;
import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.thermal.HeatDemand;
import com.more_recipes.even_more_recipes.tiered_fluids.FluidTier;
import com.more_recipes.even_more_recipes.tiered_fluids.TieredBoiler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Coke Firebox's fuel and burn logic. One fuel slot ({@code #c:coal_coke}; a Block of Coke counts as 9 Coke).
 * The block is KINDLED whenever it has fuel, so a recipe waiting for Heated can start, and Coke is only burnt while
 * there is work: the Basin above waits for Heated ({@link HeatDemand}), a machine above says it needs Heated
 * ({@link HeatDemander}), or the boiler above has engines running. Burn time is counted in "Kindled ticks": 1 Coke is
 * {@value #UNITS_PER_COKE} of them, Kindled spends 1 per tick (1 Coke per 2400 ticks), Seething spends
 * {@value #SEETHING_RATE} per tick (1 Coke per 300 ticks).
 *
 * It turns SEETHING (Superheated) only while the work above is Superheated AND a HOT blast from a Fuel Gas Hot Blast
 * Stove with strength of at least {@value #MIN_BLAST_STRENGTH} arrived within {@link Temperature#AIR_TIMEOUT} ticks.
 * Without it a Superheated demand stays KINDLED and burns nothing (the goggles say a hot blast is needed).
 */
public class CokeFireboxBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HotBlastTarget, BuffHeater {

    public static final int UNITS_PER_COKE = 2400;
    public static final int SEETHING_RATE = 8;
    public static final float MIN_BLAST_STRENGTH = 0.5f;
    /** How often the work is looked up (a basin probe is not free). */
    public static final int CHECK_INTERVAL = 10;
    /** While burning, the client is told the burn time this often. */
    private static final int SYNC_INTERVAL = 20;

    private static final TagKey<Item> COKE = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:coal_coke"));
    private static final TagKey<Item> COKE_BLOCKS =
        TagKey.create(Registries.ITEM, ResourceLocation.parse("c:storage_blocks/coal_coke"));

    /** What the Firebox is working on, for the burn rate and the goggles. */
    public enum Need { IDLE, HEATED, SUPERHEATED, BOILER, BLOCKED }

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isFuel(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IItemHandler itemHandler = new FuelHandler();

    /** Kindled ticks left of the Coke being burnt. */
    private int fuelUnits;
    private int checkCooldown;
    private int syncCooldown;
    private Need need = Need.IDLE;
    private boolean blastOk;
    /**
     * I8 Smokestacks: the best column standing beside the Firebox (the block above is the machine it heats). Only the fuel
     * part applies: the Firebox has no temperature or speed.
     */
    private SmokestackDraft.Draft draft = SmokestackDraft.Draft.NONE;
    private int draftCooldown;

    // Set by onHotBlast (server only, every tick the stove blows), read on our own tick. Not saved: the stove repeats it.
    private long lastBlastTick = Long.MIN_VALUE / 2;
    private BlastGrade blastGrade = BlastGrade.WARM;
    private float blastStrength;

    public CokeFireboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isFuel(ItemStack stack) {
        return stack.is(COKE) || stack.is(COKE_BLOCKS);
    }

    private static int unitsOf(ItemStack stack) {
        return stack.is(COKE_BLOCKS) ? UNITS_PER_COKE * 9 : stack.is(COKE) ? UNITS_PER_COKE : 0;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** Takes the whole fuel stack out (empty hand click). */
    public ItemStack takeFuel() {
        return inventory.extractItem(0, inventory.getStackInSlot(0).getCount(), false);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public void onHotBlast(float strength, BlastGrade grade) {
        if (level == null || level.isClientSide)
            return;
        lastBlastTick = level.getGameTime();
        blastGrade = grade;
        blastStrength = strength;
    }

    private boolean hasFuel() {
        return fuelUnits > 0 || !inventory.getStackInSlot(0).isEmpty();
    }

    private boolean hotBlast(long now) {
        return now - lastBlastTick <= Temperature.AIR_TIMEOUT && blastGrade.atLeast(BlastGrade.HOT)
            && blastStrength >= MIN_BLAST_STRENGTH;
    }

    /** Kindled ticks spent per tick for this heat and work. */
    private static int rate(HeatLevel heat, Need need) {
        if (heat == HeatLevel.SEETHING)
            return SEETHING_RATE;
        return heat == HeatLevel.KINDLED && (need == Need.HEATED || need == Need.BOILER) ? 1 : 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (draftCooldown-- <= 0) {
            draftCooldown = 19;
            List<BlockPos> sides = new java.util.ArrayList<>(4);
            for (Direction side : Direction.Plane.HORIZONTAL)
                sides.add(worldPosition.relative(side));
            SmokestackDraft.Draft found = SmokestackDraft.best(level, sides, false);
            if (!found.equals(draft)) {
                draft = found;
                sendData();
            }
        }

        boolean fuel = hasFuel();
        Need newNeed = need;
        if (!fuel)
            newNeed = Need.IDLE;
        else if (checkCooldown-- <= 0) {
            checkCooldown = CHECK_INTERVAL - 1;
            newNeed = findNeed();
        }
        if (!fuel)
            checkCooldown = 0;

        boolean blast = hotBlast(level.getGameTime());
        boolean changed = newNeed != need || blast != blastOk;
        need = newNeed;
        blastOk = blast;

        HeatLevel heat = !fuel ? HeatLevel.NONE
            : need == Need.SUPERHEATED && blast ? HeatLevel.SEETHING : HeatLevel.KINDLED;
        setHeat(heat);

        int rate = rate(heat, need);
        if (rate > 0) {
            if (fuelUnits <= 0) {
                ItemStack stack = inventory.getStackInSlot(0);
                int units = unitsOf(stack);
                if (units > 0) {
                    inventory.extractItem(0, 1, false);
                    // I8 Smokestacks: the draft cuts fuel use, so the item holds more burn time.
                    fuelUnits = Math.round(units / draft.fuel());
                }
            }
            fuelUnits = Math.max(0, fuelUnits - MachineBuffs.burnScale(this, rate)); // Maintenance Fuel Economy
            if (syncCooldown-- <= 0) {
                syncCooldown = SYNC_INTERVAL - 1;
                changed = true;
            }
            setChanged();
        } else
            syncCooldown = 0;
        if (changed)
            sendData();
    }

    private Need findNeed() {
        // A boiler above with engines to run.
        if (level.getBlockEntity(worldPosition.above()) instanceof FluidTankBlockEntity tankAbove) {
            FluidTankBlockEntity controller = tankAbove.getControllerBE();
            if (controller != null && controller.boiler != null && controller.boiler.attachedEngines > 0) {
                // Boilers of the compressed and Blazesteel tiers ignore every heat but Ultra.
                FluidTier tier = ((TieredBoiler) controller.boiler).createevenmorerecipes$getTier();
                return tier != null && tier.needsUltraHeat() ? Need.BLOCKED : Need.BOILER;
            }
            return Need.IDLE;
        }
        HeatCondition demand = level.getBlockEntity(worldPosition.above()) instanceof HeatDemander machine
            ? machine.heatDemand() : HeatDemand.required(level, worldPosition);
        return demand == HeatCondition.HEATED ? Need.HEATED : demand == HeatCondition.SUPERHEATED ? Need.SUPERHEATED
            : Need.IDLE;
    }

    private void setHeat(HeatLevel heat) {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof CokeFireboxBlock) || state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == heat)
            return;
        level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, heat), 3);
        if (heat == HeatLevel.SEETHING)
            FoundryAdvancements.FIREBOX_SEETHING.get().triggerNear(level, worldPosition);
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inventory);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Fuel", inventory.serializeNBT(registries));
        compound.putInt("FuelUnits", fuelUnits);
        if (clientPacket) {
            compound.putInt("Need", need.ordinal());
            compound.putBoolean("BlastOk", blastOk);
            compound.putInt("Draft", draft.pack());
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        inventory.deserializeNBT(registries, compound.getCompound("Fuel"));
        fuelUnits = compound.getInt("FuelUnits");
        if (clientPacket) {
            need = Need.values()[Math.min(compound.getInt("Need"), Need.values().length - 1)];
            blastOk = compound.getBoolean("BlastOk");
            draft = SmokestackDraft.Draft.unpack(compound.getInt("Draft"));
        }
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.coke_firebox")));
        HeatLevel heat = getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL);
        String heatKey = heat == HeatLevel.SEETHING ? "seething" : heat == HeatLevel.KINDLED ? "kindled" : "out";
        ChatFormatting heatColor = heat == HeatLevel.SEETHING ? ChatFormatting.AQUA
            : heat == HeatLevel.KINDLED ? ChatFormatting.GOLD : ChatFormatting.RED;
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.coke_firebox.heat").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.coke_firebox.heat." + heatKey).withStyle(heatColor))
            .forGoggles(tooltip, 1);

        ItemStack stack = inventory.getStackInSlot(0);
        int stored = stack.getCount() * (stack.is(COKE_BLOCKS) ? 9 : 1);
        int totalUnits = fuelUnits + Math.round(stack.getCount() * unitsOf(stack) / draft.fuel());
        CreateLang.builder()
            .add(Component.translatable("createevenmorerecipes.coke_firebox.fuel").withStyle(ChatFormatting.GRAY))
            .space()
            .add(Component.translatable("createevenmorerecipes.coke_firebox.fuel_count", stored)
                .withStyle(stored > 0 ? ChatFormatting.GOLD : ChatFormatting.RED))
            .forGoggles(tooltip, 1);

        if (totalUnits > 0) {
            int rate = Math.max(1, rate(heat, need));
            CreateLang.builder()
                .add(Component.translatable("createevenmorerecipes.coke_firebox.burn_time").withStyle(ChatFormatting.GRAY))
                .space()
                .add(Component.literal(formatTicks(totalUnits / rate)).withStyle(ChatFormatting.GOLD))
                .forGoggles(tooltip, 1);
        }

        String work = switch (need) {
            case HEATED -> "heated";
            case SUPERHEATED -> blastOk ? "superheated" : "needs_blast";
            case BOILER -> "boiler";
            case BLOCKED -> "blocked";
            default -> "idle";
        };
        ChatFormatting workColor = need == Need.BLOCKED || (need == Need.SUPERHEATED && !blastOk) ? ChatFormatting.YELLOW
            : need == Need.IDLE ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN;
        tooltip.add(Component.literal("     ").append(
            Component.translatable("createevenmorerecipes.coke_firebox.work." + work).withStyle(workColor)));
        draft.addGoggles(tooltip, false, true);
        if (blastOk)
            tooltip.add(Component.literal("     ").append(
                Component.translatable("createevenmorerecipes.coke_firebox.blast").withStyle(ChatFormatting.AQUA)));
        return true;
    }

    private static String formatTicks(int ticks) {
        int seconds = ticks / 20;
        return seconds >= 60 ? (seconds / 60) + "m " + (seconds % 60) + "s" : seconds + "s";
    }

    // ---- Capability ---------------------------------------------------------------------------------------------

    /** Insert only: Coke and Blocks of Coke (hoppers, funnels, arms); the fuel can't be pulled back out by automation. */
    private class FuelHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            // Maintenance: a Fuel Economy additive fed in by a funnel is applied, one at a time, not stored.
            if (stack.getItem() instanceof com.more_recipes.even_more_recipes.maintenance.BuffItem additive
                && additive.grade().channel() == com.more_recipes.even_more_recipes.maintenance.BuffChannel.FUEL) {
                if (!MachineBuffs.canApply(CokeFireboxBlockEntity.this, additive.grade()))
                    return stack;
                if (!simulate)
                    MachineBuffs.apply(CokeFireboxBlockEntity.this, additive.grade(), additive.grade().ticks());
                return stack.copyWithCount(stack.getCount() - 1);
            }
            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return inventory.isItemValid(slot, stack);
        }
    }
}
