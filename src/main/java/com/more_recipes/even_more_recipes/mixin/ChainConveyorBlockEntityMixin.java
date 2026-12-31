package com.more_recipes.even_more_recipes.mixin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.more_recipes.even_more_recipes.logistics_node.NodeHolder;
import com.more_recipes.even_more_recipes.network.chain.ChainLinkHolder;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRoutingTable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Our state on Create's chain conveyor links, saved and synced with the conveyor:
 * <ul>
 * <li>Logistics Nodes (see LogisticsNodes): filter the routes advertised across a link and the links packages leave
 * by, and drop with their link;</li>
 * <li>Reinforced Chain links (see ReinforcedChains): faster, more capacity, give back Reinforced Chain, and the crate
 * routing table that only spreads across them.</li>
 * </ul>
 */
@Mixin(ChainConveyorBlockEntity.class)
public abstract class ChainConveyorBlockEntityMixin implements NodeHolder, ChainLinkHolder {

    @Unique
    private Map<BlockPos, AddressFilter> createevenmorerecipes$nodes = new HashMap<>();

    @Unique
    private Set<BlockPos> createevenmorerecipes$reinforced = new HashSet<>();

    @Unique
    private final ChainConveyorRoutingTable createevenmorerecipes$heavyTable = new ChainConveyorRoutingTable();

    @Unique
    private final Map<BlockPos, Boolean> createevenmorerecipes$switchStates = new HashMap<>();

    @Override
    public Map<BlockPos, AddressFilter> createevenmorerecipes$nodes() {
        return createevenmorerecipes$nodes;
    }

    @Override
    public Map<BlockPos, Boolean> createevenmorerecipes$switchStates() {
        return createevenmorerecipes$switchStates;
    }

    @Override
    public Set<BlockPos> createevenmorerecipes$reinforced() {
        return createevenmorerecipes$reinforced;
    }

    @Override
    public ChainConveyorRoutingTable createevenmorerecipes$heavyTable() {
        return createevenmorerecipes$heavyTable;
    }

    @Unique
    private ChainConveyorBlockEntity createevenmorerecipes$self() {
        return (ChainConveyorBlockEntity) (Object) this;
    }

    // Routing

    /** The crate table ages alongside Create's; a change in it makes Create advertise (and so ours too). */
    @Inject(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;tick()V", shift = At.Shift.AFTER),
        remap = false)
    private void createevenmorerecipes$tickHeavyTable(CallbackInfo ci) {
        createevenmorerecipes$heavyTable.tick();
        LogisticsNodes.tickSwitches(createevenmorerecipes$self());
        if (createevenmorerecipes$heavyTable.changed)
            createevenmorerecipes$self().routingTable.changed = true;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;advertiseTo(Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;)V"),
        remap = false)
    private void createevenmorerecipes$advertise(ChainConveyorRoutingTable table, BlockPos connection,
                                                ChainConveyorRoutingTable other, Operation<Void> original) {
        ChainConveyorBlockEntity self = createevenmorerecipes$self();
        original.call(LogisticsNodes.advertisedTable(self, table, connection), connection, other);
        // Crate routes only spread across reinforced links.
        createevenmorerecipes$heavyTable.changed = false;
        if (createevenmorerecipes$reinforced.contains(connection)
            && self.getLevel().getBlockEntity(self.getBlockPos().offset(connection)) instanceof ChainConveyorBlockEntity neighbour)
            LogisticsNodes.advertisedTable(self, createevenmorerecipes$heavyTable, connection)
                .advertiseTo(connection, ReinforcedChains.heavyTable(neighbour));
    }

    /** Crates leave by the crate table's routes (reinforced links only); everything else by Create's. */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;getExitFor(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;"),
        remap = false)
    private BlockPos createevenmorerecipes$exit(ChainConveyorRoutingTable table, ItemStack box, Operation<BlockPos> original) {
        if (CargoCrates.isCrate(box))
            table = createevenmorerecipes$heavyTable;
        if (createevenmorerecipes$nodes.isEmpty())
            return original.call(table, box);
        return LogisticsNodes.exitFor(createevenmorerecipes$self(), table, box);
    }

    // Reinforced links: speed, capacity, drops

    /**
     * Create advances a package along a link by {@code serverSpeed * distancePerTick}, then clamps it to the link's
     * length. On a reinforced link, scale that step.
     */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(FF)F", ordinal = 0), remap = false)
    private float createevenmorerecipes$reinforcedSpeed(float length, float position, Operation<Float> original,
                                                        @Local(name = "target") BlockPos target,
                                                        @Local(name = "prevChainPosition") float previous) {
        if (createevenmorerecipes$reinforced.contains(target))
            position = previous + (position - previous) * ReinforcedChains.SPEED_MULTIPLIER;
        return original.call(length, position);
    }

    @ModifyExpressionValue(method = {"canAcceptMorePackages", "canAcceptMorePackagesFromOtherConveyor"}, at = @At(value = "INVOKE",
        target = "Lnet/createmod/catnip/config/ConfigBase$ConfigInt;get()Ljava/lang/Object;"), remap = false)
    private Object createevenmorerecipes$reinforcedCapacity(Object capacity) {
        if (createevenmorerecipes$reinforced.isEmpty())
            return capacity;
        return (Integer) capacity * ReinforcedChains.CAPACITY_MULTIPLIER;
    }

    @Inject(method = "chainDestroyed", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$startDrops(BlockPos target, boolean spawnDrops, boolean sendEffect, CallbackInfo ci) {
        ReinforcedChains.setDroppingReinforced(createevenmorerecipes$reinforced.contains(target));
    }

    @Inject(method = "chainDestroyed", at = @At("RETURN"), remap = false)
    private void createevenmorerecipes$endDrops(BlockPos target, boolean spawnDrops, boolean sendEffect, CallbackInfo ci) {
        ReinforcedChains.setDroppingReinforced(false);
    }

    /** Chains dropped along the link, one per point. */
    @ModifyArg(method = "lambda$chainDestroyed$1", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;)V"), remap = false)
    private ItemLike createevenmorerecipes$dropAlongChain(ItemLike item) {
        return ReinforcedChains.refund(item, ReinforcedChains.droppingReinforced());
    }

    /** Chains popped at the conveyor when the link has no points to drop them along. */
    @ModifyArg(method = "chainDestroyed", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;I)V"), remap = false)
    private ItemLike createevenmorerecipes$dropAtConveyor(ItemLike item) {
        return ReinforcedChains.refund(item, ReinforcedChains.droppingReinforced());
    }

    /** A new link starts plain; the connection packet marks it reinforced afterwards when made of Reinforced Chain. */
    @Inject(method = "addConnectionTo", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$newLink(BlockPos target, CallbackInfoReturnable<Boolean> cir) {
        createevenmorerecipes$reinforced.remove(target.subtract(createevenmorerecipes$self().getBlockPos()));
    }

    @Inject(method = "removeConnectionTo", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$removeLink(BlockPos target, CallbackInfoReturnable<Boolean> cir) {
        ChainConveyorBlockEntity self = createevenmorerecipes$self();
        LogisticsNodes.onConnectionRemoved(self, target);
        BlockPos connection = target.subtract(self.getBlockPos());
        if (createevenmorerecipes$reinforced.remove(connection))
            self.routingTable.changed = true;
    }

    // Saving and syncing

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (!createevenmorerecipes$nodes.isEmpty()) {
            ListTag list = new ListTag();
            createevenmorerecipes$nodes.forEach((connection, node) -> {
                CompoundTag entry = new CompoundTag();
                entry.put("Connection", NbtUtils.writeBlockPos(connection));
                entry.put("Filter", AddressFilter.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), node).getOrThrow());
                list.add(entry);
            });
            tag.put("LogisticsNodes", list);
        }
        if (!createevenmorerecipes$reinforced.isEmpty()) {
            ListTag list = new ListTag();
            for (BlockPos connection : createevenmorerecipes$reinforced)
                list.add(NbtUtils.writeBlockPos(connection));
            tag.put("ReinforcedChains", list);
        }
    }

    @Inject(method = "read", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        createevenmorerecipes$nodes.clear();
        ListTag list = tag.getList("LogisticsNodes", Tag.TAG_COMPOUND);
        ChainConveyorBlockEntity self = createevenmorerecipes$self();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            NbtUtils.readBlockPos(entry, "Connection").ifPresent(connection -> {
                if (self.connections.contains(connection))
                    AddressFilter.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), entry.get("Filter")).result()
                        .ifPresent(node -> createevenmorerecipes$nodes.put(connection, node));
            });
        }
        createevenmorerecipes$reinforced.clear();
        ListTag reinforced = tag.getList("ReinforcedChains", Tag.TAG_INT_ARRAY);
        for (Tag entry : reinforced) {
            BlockPos connection = NbtUtils.readBlockPos(wrap(entry), "Pos").orElse(null);
            if (connection != null && self.connections.contains(connection))
                createevenmorerecipes$reinforced.add(connection);
        }
    }

    /** NbtUtils.readBlockPos reads from a compound key; wrap a bare int array in one. */
    @Unique
    private static CompoundTag wrap(Tag tag) {
        CompoundTag compound = new CompoundTag();
        compound.put("Pos", tag);
        return compound;
    }

    /** A contraption moved and rotated the conveyor: its connection offsets were rotated, so rotate our keys too. */
    @Inject(method = "transform", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$transform(BlockEntity be, StructureTransform transform, CallbackInfo ci) {
        if (!createevenmorerecipes$nodes.isEmpty()) {
            Map<BlockPos, AddressFilter> rotated = new HashMap<>();
            createevenmorerecipes$nodes.forEach((connection, node) -> rotated.put(transform.applyWithoutOffset(connection), node));
            createevenmorerecipes$nodes = rotated;
        }
        if (!createevenmorerecipes$reinforced.isEmpty()) {
            Set<BlockPos> rotated = new HashSet<>();
            for (BlockPos connection : createevenmorerecipes$reinforced)
                rotated.add(transform.applyWithoutOffset(connection));
            createevenmorerecipes$reinforced = rotated;
        }
    }
}
