package com.more_recipes.even_more_recipes.logext.gauge;

import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterPackagerBlockEntity;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Gauge Guard: holds back a panel's requests while it is not worth sending one: too many items already promised and not yet
 * delivered (limit set on the plate, scroll {@value #STEP} to {@value #STEP}x{@value #MAX_STEPS}, default
 * {@value #DEFAULT_STEPS}x{@value #STEP}), or, on a restocker, the inventory it fills has no room for its item. The pause is the
 * Gauge Gate's (stock is still checked, nothing is sent) but per panel: the other panels of the block carry on. Each panel is
 * judged at most every {@value #CHECK_TICKS} ticks and the result cached.
 */
public class GaugeGuardBlockEntity extends GaugeExtBlockEntity {

    public static final int STEP = 16;
    public static final int MAX_STEPS = 64;
    public static final int DEFAULT_STEPS = 8;
    public static final int CHECK_TICKS = 10;
    private static final int PROMISES = 1;
    private static final int FULL = 2;

    private ScrollValueBehaviour limit;
    private final long[] checkedAt = new long[4];
    private final int[] why = new int[4];
    private int shown;
    private int refreshIn = 1;

    public GaugeGuardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        java.util.Arrays.fill(checkedAt, Long.MIN_VALUE / 2);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        limit = new ScrollValueBehaviour(Component.translatable(KEY + "guard.label"), this, new VaultFilterBlockEntity.PlateSlot()) {
            { value = DEFAULT_STEPS; }
        };
        limit.between(1, MAX_STEPS);
        limit.withFormatter(v -> String.valueOf(v * STEP));
        limit.withCallback(v -> java.util.Arrays.fill(checkedAt, Long.MIN_VALUE / 2));
        behaviours.add(limit);
    }

    public int limit() {
        return (limit == null ? DEFAULT_STEPS : limit.getValue()) * STEP;
    }

    /** Why a panel should wait: a bit mask of {@link #PROMISES} and {@link #FULL}, 0 = go ahead. */
    private int judge(FactoryPanelBehaviour panel) {
        ItemStack item = panel.getFilter();
        if (item.isEmpty())
            return 0;
        int reason = 0;
        if (panel.getPromised() >= limit())
            reason |= PROMISES;
        FactoryPanelBlockEntity gauge = gauge();
        if (gauge != null && gauge.restocker) {
            PackagerBlockEntity packager = gauge.getRestockedPackager();
            if (FluidStock.is(item)) {
                IFluidHandler tank = packager instanceof CanisterPackagerBlockEntity canisters ? canisters.tank() : null;
                if (tank != null && tank.fill(FluidStock.fluid(item), IFluidHandler.FluidAction.SIMULATE) <= 0)
                    reason |= FULL;
                return reason;
            }
            IItemHandler inventory = packager == null || !packager.targetInventory.hasInventory() ? null
                : packager.targetInventory.getInventory();
            if (inventory != null && !ItemHandlerHelper.insertItem(inventory, item.copyWithCount(1), true).isEmpty())
                reason |= FULL;
        }
        return reason;
    }

    @Override
    public boolean closes(FactoryPanelBehaviour panel) {
        if (level == null || level.isClientSide)
            return false;
        int slot = panel.slot.ordinal();
        long now = level.getGameTime();
        if (now - checkedAt[slot] >= CHECK_TICKS || checkedAt[slot] > now) {
            checkedAt[slot] = now;
            why[slot] = judge(panel);
        }
        return why[slot] != 0;
    }

    private int holdingMask() {
        int mask = 0;
        for (int i = 0; i < 4; i++)
            mask |= why[i] << (i * 2);
        return mask;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --refreshIn > 0)
            return;
        refreshIn = CHECK_TICKS * 2;
        for (FactoryPanelBehaviour panel : panels())
            closes(panel);
        if (holdingMask() != shown) {
            shown = holdingMask();
            setChanged();
            sendData();
        }
    }

    @Override
    protected void detached(FactoryPanelBlockEntity gauge) {
        java.util.Arrays.fill(why, 0);
        shown = 0;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Holding", shown);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        shown = tag.getInt("Holding");
    }

    private int count(int bit) {
        int n = 0;
        for (int i = 0; i < 4; i++)
            if (((shown >> (i * 2)) & bit) != 0)
                n++;
        return n;
    }

    private MutableComponent state() {
        if (shown == 0)
            return Component.translatable(KEY + "guard.clear", limit());
        return Component.translatable(KEY + "guard.holding", count(PROMISES), count(FULL), limit());
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(state());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(state(), shown == 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
    }
}
