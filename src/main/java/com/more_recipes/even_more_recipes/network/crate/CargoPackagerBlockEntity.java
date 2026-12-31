package com.more_recipes.even_more_recipes.network.crate;

import com.more_recipes.even_more_recipes.compressed_packager.CompressedPackagerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Packs up to {@link CargoCrates#SLOTS} stacks into a Cargo Crate instead of 9 into a package
 * ({@code PackagerBlockEntityCrateMixin} tests for this class). Unpacks packages and crates alike.
 */
public class CargoPackagerBlockEntity extends CompressedPackagerBlockEntity {

    public CargoPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** How many stacks one box holds (the Container Packager and Pallet Wrapper override this). */
    public int boxSlots() {
        return CargoCrates.SLOTS;
    }

    /** Boxes up the gathered stacks ({@code PackagerBlockEntityCrateMixin} calls this instead of Create's random package). */
    public ItemStack box(ItemStackHandler contents) {
        return CargoCrates.containing(contents);
    }

    public static <T extends CargoPackagerBlockEntity> void registerCargoCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }
}
