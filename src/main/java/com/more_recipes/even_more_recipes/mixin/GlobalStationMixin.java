package com.more_recipes.even_more_recipes.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.more_recipes.even_more_recipes.network.postbox.CargoPostboxes;
import com.simibubi.create.content.trains.station.GlobalPackagePort;
import com.simibubi.create.content.trains.station.GlobalStation;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Cargo ports at train stations (see CargoPostboxes): a train only unloads Cargo Crates into a Cargo Postbox's port,
 * and the station saves which ports are cargo ports with the rest of each port's data.
 */
@Mixin(GlobalStation.class)
public abstract class GlobalStationMixin {

    private static final String CARGO_KEY = "CreateEvenMoreRecipesCargo";
    private static final String FREIGHT_KEY = "CreateEvenMoreRecipesFreight";

    /** Unloading packages from the train into the station's ports (Create's second insert; the first loads the train). */
    @WrapOperation(method = "runMailTransfer", at = @At(value = "INVOKE",
        target = "Lnet/neoforged/neoforge/items/ItemHandlerHelper;insertItemStacked(Lnet/neoforged/neoforge/items/IItemHandler;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/item/ItemStack;",
        ordinal = 1), remap = false)
    private ItemStack createevenmorerecipes$cratesToCargoPorts(IItemHandler inventory, ItemStack box, boolean simulate,
                                                             Operation<ItemStack> original,
                                                             @Local(name = "port") GlobalPackagePort port) {
        if (!CargoPostboxes.accepts(port, box))
            return box;
        return original.call(inventory, box, simulate);
    }

    @ModifyReturnValue(method = "lambda$write$1", at = @At("RETURN"), remap = false)
    private static CompoundTag createevenmorerecipes$writeCargo(CompoundTag tag,
                                                              @Local(argsOnly = true) Map.Entry<BlockPos, GlobalPackagePort> entry) {
        if (CargoPostboxes.isCargo(entry.getValue()))
            tag.putBoolean(CARGO_KEY, true);
        if (CargoPostboxes.isFreight(entry.getValue()))
            tag.putBoolean(FREIGHT_KEY, true);
        return tag;
    }

    @WrapOperation(method = "lambda$read$0", at = @At(value = "INVOKE",
        target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), remap = false)
    private Object createevenmorerecipes$readCargo(Map<Object, Object> ports, Object pos, Object port, Operation<Object> original,
                                                  @Local(argsOnly = true) CompoundTag tag) {
        CargoPostboxes.setCargo((GlobalPackagePort) port, tag.getBoolean(CARGO_KEY));
        CargoPostboxes.setFreight((GlobalPackagePort) port, tag.getBoolean(FREIGHT_KEY));
        return original.call(ports, pos, port);
    }
}
