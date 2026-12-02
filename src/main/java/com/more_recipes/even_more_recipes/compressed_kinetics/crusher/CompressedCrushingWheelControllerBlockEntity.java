package com.more_recipes.even_more_recipes.compressed_kinetics.crusher;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create's crushing controller, crushing {@value #SPEED_MULTIPLIER}x faster. Bonus outputs (those with a chance
 * below 100%) miss half as often: CrushingWheelControllerBlockEntityMixin rolls {@link #boostChances} instead.
 * Like Create's, it crushes the whole stack it takes in.
 */
public class CompressedCrushingWheelControllerBlockEntity extends CrushingWheelControllerBlockEntity {

    public static final int SPEED_MULTIPLIER = 2;

    public CompressedCrushingWheelControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Create registers the item handler for its own block entity type only. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event,
                                            BlockEntityType<CompressedCrushingWheelControllerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> be.inventory);
    }

    @Override
    public void tick() {
        // crushingspeed drives both the processing time and how fast entities are pulled through.
        float speed = crushingspeed;
        crushingspeed = speed * SPEED_MULTIPLIER;
        try {
            super.tick();
        } finally {
            crushingspeed = speed;
        }
    }

    /** The recipe's outputs with every chance below 1 moved halfway to 1 (75% becomes 87.5%). */
    public static List<ProcessingOutput> boostChances(List<ProcessingOutput> outputs) {
        List<ProcessingOutput> boosted = new ArrayList<>(outputs.size());
        for (ProcessingOutput output : outputs) {
            float chance = output.getChance();
            boosted.add(chance >= 1 ? output : new ProcessingOutput(output.getStack(), chance + (1 - chance) / 2));
        }
        return boosted;
    }
}
