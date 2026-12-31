package com.more_recipes.even_more_recipes.pyro;

import java.util.List;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Ash Pan: every {@value #INTERVAL} ticks it asks the block above how long it burned ({@link AshSource}, or a Create Blaze Burner
 * on regular fuel: a Blaze Cake and the Extreme Burner leave nothing) and turns the burn time into Wood Ash (slot 0) and Soot (slot 1)
 * at the {@link PyroFuels} rates, a fraction carried. A full slot stops that product; it never loses items. Hoppers, Funnels and Arms
 * may take from it, nothing may be put in.
 */
public class AshPanBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public static final int INTERVAL = 20;
    private static final int ASH = 0, SOOT = 1;

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false; // output only; the pan fills it with setStackInSlot
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private float ashCarry, sootCarry;
    private int timer;

    public AshPanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStackHandler items() {
        return items;
    }

    public void sync() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    public void serverTick() {
        if (++timer < INTERVAL)
            return;
        timer = 0;
        BlockEntity above = level.getBlockEntity(worldPosition.above());
        int ticks = 0;
        float ash = PyroFuels.DEFAULT_ASH, soot = PyroFuels.DEFAULT_SOOT;
        if (above instanceof AshSource source) {
            ticks = source.takeBurnedTicks();
            ash = source.ashRate();
            soot = source.sootRate();
        } else if (above instanceof BlazeBurnerBlockEntity burner && !(burner instanceof ExtremeBlazeBurnerBlockEntity)
            && !burner.isCreative() && burner.getActiveFuel() == BlazeBurnerBlockEntity.FuelType.NORMAL
            && burner.getRemainingBurnTime() > 0) {
            ticks = INTERVAL;
        }
        if (ticks <= 0)
            return;
        if (com.more_recipes.even_more_recipes.pyro.upgrades.PyroUpgrades.scrubbed(level, worldPosition.above()))
            soot = 0;
        int before = items.getStackInSlot(ASH).getCount() + items.getStackInSlot(SOOT).getCount();
        ashCarry = stock(ASH, ExpansionItems.WOOD_ASH.get(), ashCarry + ash * ticks / 1000f);
        sootCarry = stock(SOOT, Pyro.SOOT.get(), sootCarry + soot * ticks / 1000f);
        if (items.getStackInSlot(ASH).getCount() + items.getStackInSlot(SOOT).getCount() != before)
            sync();
        else
            level.blockEntityChanged(worldPosition); // only the carried fraction moved
    }

    /** Moves the whole items of {@code amount} into the slot (room permitting) and returns the fraction left, capped below 1 when full. */
    private float stock(int slot, Item item, float amount) {
        ItemStack stack = items.getStackInSlot(slot);
        while (amount >= 1f) {
            if (stack.getCount() >= item.getDefaultMaxStackSize())
                return 0.99f;
            stack = stack.isEmpty() ? new ItemStack(item) : stack.copyWithCount(stack.getCount() + 1);
            items.setStackInSlot(slot, stack);
            amount -= 1f;
        }
        return amount;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", items.serializeNBT(registries));
        tag.putFloat("AshCarry", ashCarry);
        tag.putFloat("SootCarry", sootCarry);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("Items"));
        ashCarry = tag.getFloat("AshCarry");
        sootCarry = tag.getFloat("SootCarry");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "ash_pan");
        PyroGoggles.value(tooltip, "ash", items.getStackInSlot(ASH).getCount(), ChatFormatting.GOLD);
        PyroGoggles.value(tooltip, "soot", items.getStackInSlot(SOOT).getCount(), ChatFormatting.DARK_GRAY);
        return true;
    }
}
