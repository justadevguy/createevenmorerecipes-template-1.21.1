package com.more_recipes.even_more_recipes.logext.gauge;

import com.more_recipes.even_more_recipes.supply.FluidGauge;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.logext.vault.VaultFilterBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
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

/**
 * Gauge Priority: gives the gauge a request priority ({@value #MIN} to {@value #MAX}, scroll on the plate, default
 * {@value #DEFAULT}; a gauge without one is 0). While the gauge is short and nothing on its way covers it, the inputs of one
 * request are held back from every gauge of lower priority on the same networks ({@link GaugePriorities}); a restocker holds back
 * what it is missing (at most {@value #RESTOCK_STACKS} stacks). A waiting higher gauge keeps its inputs back even when it lacks
 * something else, which is what lets it catch up. Equal priorities do not hold back from each other.
 */
public class GaugePriorityBlockEntity extends GaugeExtBlockEntity {

    public static final int MIN = 1;
    public static final int MAX = 10;
    public static final int DEFAULT = 5;
    public static final int CLAIM_TICKS = 20;
    public static final int RESTOCK_STACKS = 9;

    private ScrollValueBehaviour rank;
    private int claimIn;
    private int held;

    public GaugePriorityBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        claimIn = 1 + (pos.hashCode() & 7);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        rank = new ScrollValueBehaviour(Component.translatable(KEY + "priority.label"), this, new VaultFilterBlockEntity.PlateSlot()) {
            { value = DEFAULT; }
        };
        rank.between(MIN, MAX);
        behaviours.add(rank);
    }

    @Override
    public int priority() {
        return rank == null ? DEFAULT : rank.getValue();
    }

    /** Whether a panel is short, not covered by promises, not paused and about to request. */
    private static boolean wanting(FactoryPanelBehaviour panel, GaugeExt ext) {
        return !panel.getFilter().isEmpty() && panel.count > 0 && !panel.satisfied && !panel.promisedSatisfied
            && !panel.redstonePowered && !panel.waitingForNetwork && !panel.recipeAddress.isBlank()
            && (ext == null || !ext.closed(panel));
    }

    private List<GaugePriorities.Claim> claims() {
        List<GaugePriorities.Claim> claims = new ArrayList<>();
        FactoryPanelBlockEntity gauge = gauge();
        if (gauge == null || getLevel() == null)
            return claims;
        GaugeExt ext = GaugeExt.of(gauge);
        for (FactoryPanelBehaviour panel : panels()) {
            if (!wanting(panel, ext))
                continue;
            if (gauge.restocker) {
                ItemStack item = panel.getFilter();
                int max = item.getMaxStackSize();
                int demand = panel.getAmount() * (panel.upTo ? 1 : max);
                int missing = Math.clamp(demand - panel.getLevelInStorage(), 0,
                    FluidGauge.isFluid(panel) ? FluidGauge.RESTOCK_CAP : max * RESTOCK_STACKS);
                if (missing > 0)
                    claims.add(new GaugePriorities.Claim(panel.network, item.copyWithCount(1), missing));
                continue;
            }
            for (FactoryPanelConnection connection : panel.targetedBy.values()) {
                FactoryPanelBehaviour source = FactoryPanelBehaviour.at(getLevel(), connection);
                if (source == null || source.getFilter().isEmpty() || connection.amount <= 0)
                    continue;
                claims.add(new GaugePriorities.Claim(source.network, source.getFilter().copyWithCount(1), connection.amount));
            }
        }
        return claims;
    }

    private void refreshClaims() {
        List<GaugePriorities.Claim> claims = claims();
        GaugePriorities.set(this, claims);
        int now = 0;
        for (GaugePriorities.Claim claim : claims)
            now += claim.amount();
        if (now != held) {
            held = now;
            sendData();
        }
    }

    @Override
    protected void attached(FactoryPanelBlockEntity gauge) {
        claimIn = 1;
    }

    @Override
    protected void detached(FactoryPanelBlockEntity gauge) {
        GaugePriorities.clear(this);
        held = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (getLevel() == null || getLevel().isClientSide || --claimIn > 0)
            return;
        claimIn = CLAIM_TICKS;
        if (isAttached())
            refreshClaims();
        else
            GaugePriorities.clear(this);
    }

    @Override
    public void remove() {
        GaugePriorities.clear(this);
        super.remove();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket)
            tag.putInt("Held", held);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            held = tag.getInt("Held");
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + "priority.readout", priority()), Component.translatable(KEY + "priority.held", held));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + "priority.readout", priority()), ChatFormatting.GOLD));
        tooltip.add(line(Component.translatable(KEY + "priority.held", held), held > 0 ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY));
    }
}
