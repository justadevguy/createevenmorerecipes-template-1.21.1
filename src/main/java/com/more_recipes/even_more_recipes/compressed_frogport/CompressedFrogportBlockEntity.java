package com.more_recipes.even_more_recipes.compressed_frogport;

import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Create's frogport; the distinct type is what the range mixins and renderers test for. */
public class CompressedFrogportBlockEntity extends FrogportBlockEntity {

    public CompressedFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the frogport's inventory only for its own type. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<CompressedFrogportBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler);
    }
}
