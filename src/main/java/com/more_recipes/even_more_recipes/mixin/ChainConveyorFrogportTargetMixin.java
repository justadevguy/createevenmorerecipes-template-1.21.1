package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.more_recipes.even_more_recipes.network.chain.ReinforcedChains;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorRoutingTable;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Frogports on chain conveyors: Create's chain target accepts our frogports (it tests for its own block entity type);
 * a frogport that carries crates also registers its address in the crate routing table, when it sits on the
 * conveyor's loop or on a reinforced link; and crates are never thrown onto a plain link.
 */
@Mixin(targets = "com.simibubi.create.content.logistics.packagePort.PackagePortTarget$ChainConveyorFrogportTarget")
public abstract class ChainConveyorFrogportTargetMixin {

    @WrapOperation(method = "canSupport", at = @At(value = "INVOKE",
        target = "Lcom/tterrag/registrate/util/entry/BlockEntityEntry;is(Lnet/minecraft/world/level/block/entity/BlockEntity;)Z"), remap = false)
    private boolean createevenmorerecipes$compressedFrogport(BlockEntityEntry<?> entry, BlockEntity be, Operation<Boolean> original) {
        return original.call(entry, be) || be instanceof CompressedFrogportBlockEntity;
    }

    @WrapOperation(method = "register", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorRoutingTable;receivePortInfo(Ljava/lang/String;Lnet/minecraft/core/BlockPos;)V"),
        remap = false)
    private void createevenmorerecipes$registerCratePort(ChainConveyorRoutingTable table, String filter, BlockPos connection,
                                                         Operation<Void> original,
                                                         @Local(argsOnly = true) PackagePortBlockEntity port,
                                                         @Local(name = "actualBe") ChainConveyorBlockEntity conveyor) {
        original.call(table, filter, connection);
        if (ReinforcedChains.carriesCrates(port)
            && (BlockPos.ZERO.equals(connection) || ReinforcedChains.isReinforced(conveyor, connection)))
            ReinforcedChains.heavyTable(conveyor).receivePortInfo(filter, connection);
    }

    @Inject(method = "deregister", at = @At("TAIL"), remap = false)
    private void createevenmorerecipes$deregisterCratePort(PackagePortBlockEntity port, LevelAccessor level, BlockPos portPos,
                                                           CallbackInfo ci) {
        String filter = port.getFilterString();
        if (filter == null)
            return;
        if (((PackagePortTarget) (Object) this).be(level, portPos) instanceof ChainConveyorBlockEntity conveyor) {
            ChainConveyorRoutingTable heavy = ReinforcedChains.heavyTable(conveyor);
            heavy.entriesByDistance.removeIf(e -> e.endOfRoute() && e.port().equals(filter));
            heavy.changed = true;
        }
    }

    @Inject(method = "export", at = @At("HEAD"), cancellable = true, remap = false)
    private void createevenmorerecipes$noCratesOnPlainLinks(LevelAccessor level, BlockPos portPos, ItemStack box, boolean simulate,
                                                           CallbackInfoReturnable<Boolean> cir) {
        BlockPos connection = ((PackagePortTarget.ChainConveyorFrogportTarget) (Object) this).connection;
        if (connection != null && CargoCrates.isCrate(box)
            && ((PackagePortTarget) (Object) this).be(level, portPos) instanceof ChainConveyorBlockEntity conveyor
            && !ReinforcedChains.isReinforced(conveyor, connection))
            cir.setReturnValue(false);
    }
}
