package com.more_recipes.even_more_recipes.network.chain;

import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.more_recipes.even_more_recipes.network.crate.CrateCarrier;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRoutingTable;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

/**
 * Reinforced Chain: used in place of vanilla chain to connect two Create Chain Conveyors. That link
 * <ul>
 * <li>can be {@link #LENGTH_MULTIPLIER} times as long as Create's {@code maxChainConveyorLength}
 * (client check: ChainConveyorConnectionHandlerMixin; server: ChainConveyorConnectionPacketMixin);</li>
 * <li>moves packages {@link #SPEED_MULTIPLIER} times as fast;</li>
 * <li>is the only kind of link Cargo Crates travel on: crates route by a separate table that only spreads across
 * reinforced links ({@link ChainLinkHolder#createevenmorerecipes$heavyTable()}).</li>
 * </ul>
 * A conveyor with any reinforced link also carries {@link #CAPACITY_MULTIPLIER} times as many packages. Taking the
 * link apart gives back Reinforced Chain. All of it is stored on Create's conveyor by ChainConveyorBlockEntityMixin.
 */
public final class ReinforcedChains {

    public static final int LENGTH_MULTIPLIER = 2;
    public static final float SPEED_MULTIPLIER = 2;
    public static final int CAPACITY_MULTIPLIER = 2;

    /** Set while Create drops the chains of a reinforced link, so the dropped items become Reinforced Chain. */
    private static final ThreadLocal<Boolean> DROPPING_REINFORCED = ThreadLocal.withInitial(() -> false);

    public static boolean isReinforcedChain(ItemStack stack) {
        return stack.is(NetworkTier.REINFORCED_CHAIN.get());
    }

    public static ChainLinkHolder holder(ChainConveyorBlockEntity be) {
        return (ChainLinkHolder) be;
    }

    public static Set<BlockPos> reinforced(ChainConveyorBlockEntity be) {
        return holder(be).createevenmorerecipes$reinforced();
    }

    public static boolean isReinforced(ChainConveyorBlockEntity be, @Nullable BlockPos connection) {
        return connection != null && reinforced(be).contains(connection);
    }

    public static ChainConveyorRoutingTable heavyTable(ChainConveyorBlockEntity be) {
        return holder(be).createevenmorerecipes$heavyTable();
    }

    /** Marks the link between {@code be} and the conveyor at {@code connection} as reinforced, on both ends. */
    public static void setReinforced(ChainConveyorBlockEntity be, BlockPos connection) {
        mark(be, connection);
        Level level = be.getLevel();
        if (level != null && level.getBlockEntity(be.getBlockPos().offset(connection)) instanceof ChainConveyorBlockEntity other)
            mark(other, connection.multiply(-1));
    }

    private static void mark(ChainConveyorBlockEntity be, BlockPos connection) {
        reinforced(be).add(connection);
        be.routingTable.changed = true;
        be.notifyUpdate();
    }

    /** Create's maximum link length in blocks, doubled for Reinforced Chain. */
    public static int maxLength(int createLength, boolean reinforced) {
        return reinforced ? createLength * LENGTH_MULTIPLIER : createLength;
    }

    public static int createMaxLength() {
        return AllConfigs.server().kinetics.maxChainConveyorLength.get();
    }

    /** Whether a port keeps crates, and so takes part in the crate routing table. */
    public static boolean carriesCrates(PackagePortBlockEntity port) {
        return port instanceof CrateCarrier;
    }

    /** The chain item a link gives back: Reinforced Chain for a reinforced link, else what Create gives. */
    public static ItemLike refund(ItemLike original, boolean reinforced) {
        return reinforced ? NetworkTier.REINFORCED_CHAIN.get() : original;
    }

    public static void setDroppingReinforced(boolean value) {
        DROPPING_REINFORCED.set(value);
    }

    public static boolean droppingReinforced() {
        return DROPPING_REINFORCED.get();
    }

    private ReinforcedChains() {}
}
