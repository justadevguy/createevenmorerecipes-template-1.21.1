package com.more_recipes.even_more_recipes.mixin;

import java.util.HashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.logistics_node.AddressFilter;
import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.more_recipes.even_more_recipes.logistics_node.NodeHolder;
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
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Logistics Nodes on chain conveyor links (see LogisticsNodes): stores them per connection, saves and syncs them,
 * filters the routes advertised across a link and the links packages leave by, and drops a node with its link.
 */
@Mixin(ChainConveyorBlockEntity.class)
public abstract class ChainConveyorBlockEntityMixin implements NodeHolder {

    @Unique
    private Map<BlockPos, AddressFilter> createevenmorerecipes$nodes = new HashMap<>();

    @Override
    public Map<BlockPos, AddressFilter> createevenmorerecipes$nodes() {
        return createevenmorerecipes$nodes;
    }

    @Unique
    private ChainConveyorBlockEntity createevenmorerecipes$self() {
        return (ChainConveyorBlockEntity) (Object) this;
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;advertiseTo(Lnet/minecraft/core/BlockPos;Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;)V"),
        remap = false)
    private void createevenmorerecipes$advertise(ChainConveyorRoutingTable table, BlockPos connection,
                                                ChainConveyorRoutingTable other, Operation<Void> original) {
        original.call(LogisticsNodes.advertisedTable(createevenmorerecipes$self(), table, connection), connection, other);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;getExitFor(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/core/BlockPos;"),
        remap = false)
    private BlockPos createevenmorerecipes$exit(ChainConveyorRoutingTable table, ItemStack box, Operation<BlockPos> original) {
        if (createevenmorerecipes$nodes.isEmpty())
            return original.call(table, box);
        return LogisticsNodes.exitFor(createevenmorerecipes$self(), table, box);
    }

    @Inject(method = "removeConnectionTo", at = @At("HEAD"), remap = false)
    private void createevenmorerecipes$dropNode(BlockPos target, CallbackInfoReturnable<Boolean> cir) {
        LogisticsNodes.onConnectionRemoved(createevenmorerecipes$self(), target);
    }

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (createevenmorerecipes$nodes.isEmpty())
            return;
        ListTag list = new ListTag();
        createevenmorerecipes$nodes.forEach((connection, node) -> {
            CompoundTag entry = new CompoundTag();
            entry.put("Connection", NbtUtils.writeBlockPos(connection));
            entry.put("Filter", AddressFilter.CODEC.encodeStart(NbtOps.INSTANCE, node).getOrThrow());
            list.add(entry);
        });
        tag.put("LogisticsNodes", list);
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
                    AddressFilter.CODEC.parse(NbtOps.INSTANCE, entry.get("Filter")).result()
                        .ifPresent(node -> createevenmorerecipes$nodes.put(connection, node));
            });
        }
    }

    /** A contraption moved and rotated the conveyor: its connection offsets were rotated, so rotate the node keys too. */
    @Inject(method = "transform", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$transform(BlockEntity be, StructureTransform transform, CallbackInfo ci) {
        if (createevenmorerecipes$nodes.isEmpty())
            return;
        Map<BlockPos, AddressFilter> rotated = new HashMap<>();
        createevenmorerecipes$nodes.forEach((connection, node) -> rotated.put(transform.applyWithoutOffset(connection), node));
        createevenmorerecipes$nodes = rotated;
    }
}
