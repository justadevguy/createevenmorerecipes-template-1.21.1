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
    public static <T extends CompressedCrushingWheelControllerBlockEntity> void registerCapabilities(
        RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> ((CrushingWheelControllerBlockEntity) be).inventory);
    }

    /** Crushing speed compared to Create's controller. */
    protected float speedMultiplier() {
        return SPEED_MULTIPLIER;
    }

    /** The share of the way from a bonus output's chance to 100% that this tier closes (1/2: 75% becomes 87.5%). */
    protected float chanceShare() {
        return 0.5f;
    }

    @Override
    public void tick() {
        // crushingspeed drives both the processing time and how fast entities are pulled through.
        float speed = crushingspeed;
        crushingspeed = speed * speedMultiplier();
        try {
            super.tick();
        } finally {
            crushingspeed = speed;
        }
    }

    /** The recipe's outputs with every chance below 1 moved {@link #chanceShare()} of the way to 1. */
    public List<ProcessingOutput> boostChances(List<ProcessingOutput> outputs) {
        float share = chanceShare();
        List<ProcessingOutput> boosted = new ArrayList<>(outputs.size());
        for (ProcessingOutput output : outputs) {
            float chance = output.getChance();
            boosted.add(chance >= 1 ? output : new ProcessingOutput(output.getStack(), chance + (1 - chance) * share));
        }
        return boosted;
    }
}
