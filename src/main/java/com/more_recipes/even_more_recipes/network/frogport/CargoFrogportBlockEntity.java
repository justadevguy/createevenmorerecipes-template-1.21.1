package com.more_recipes.even_more_recipes.network.frogport;

import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;
import com.more_recipes.even_more_recipes.network.crate.CargoCrates;
import com.more_recipes.even_more_recipes.network.crate.CrateCarrier;
import com.more_recipes.even_more_recipes.network.crate.FreightCarrier;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packagePort.PackagePortAutomationInventoryWrapper;
import com.simibubi.create.foundation.item.SmartInventory;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * A frogport that holds Cargo Crates as well as packages: Create's port inventory refuses crates
 * (PackagePortBlockEntityCrateMixin), so this one is rebuilt without that check. As a {@link CrateCarrier} it also
 * registers its address in the crate routing table of the chain conveyor it serves.
 */
public class CargoFrogportBlockEntity extends CompressedFrogportBlockEntity implements CrateCarrier {

    public CargoFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, 18);
    }

    protected CargoFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state);
        inventory = new SmartInventory(slots, this, (slot, stack) -> PackageItem.isPackage(stack) && (this instanceof FreightCarrier || !CargoCrates.isFreight(stack)));
        itemHandler = new PackagePortAutomationInventoryWrapper(inventory, this);
    }

    /** How many times as fast as Create's frogport this one throws and catches (see FrogportBlockEntityMixin). */
    public float throwSpeed() {
        return CargoFrogportBlock.SPEED_MULTIPLIER;
    }

    public static <T extends CargoFrogportBlockEntity> void registerCargoCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler);
    }
}
