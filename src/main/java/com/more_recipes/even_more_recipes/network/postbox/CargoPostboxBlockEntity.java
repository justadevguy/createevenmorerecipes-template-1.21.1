package com.more_recipes.even_more_recipes.network.postbox;

import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.more_recipes.even_more_recipes.network.crate.CrateCarrier;
import com.more_recipes.even_more_recipes.network.crate.FreightCarrier;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortAutomationInventoryWrapper;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxBlockEntity;
import com.simibubi.create.foundation.item.SmartInventory;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** A postbox whose inventory also takes Cargo Crates (Create's refuses them, see PackagePortBlockEntityCrateMixin). */
public class CargoPostboxBlockEntity extends PostboxBlockEntity implements CrateCarrier {

    public CargoPostboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = new SmartInventory(18, this, (slot, stack) -> PackageItem.isPackage(stack) && (this instanceof FreightCarrier || !CargoCrates.isFreight(stack)));
        itemHandler = new PackagePortAutomationInventoryWrapper(inventory, this);
    }

    public static <T extends CargoPostboxBlockEntity> void registerCargoCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler);
    }
}
