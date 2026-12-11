package com.more_recipes.even_more_recipes.revolution.tiers;

import java.util.List;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.revolution.bronze.ConeCrusherBlock;
import com.more_recipes.even_more_recipes.revolution.bronze.ConeCrusherBlockEntity;
import com.more_recipes.even_more_recipes.revolution.bronze.RollingMillBlock;
import com.more_recipes.even_more_recipes.revolution.bronze.RollingMillBlockEntity;
import com.more_recipes.even_more_recipes.revolution.cast_iron.BallMillBlock;
import com.more_recipes.even_more_recipes.revolution.cast_iron.BallMillBlockEntity;
import com.more_recipes.even_more_recipes.revolution.cast_iron.RotaryKilnBlock;
import com.more_recipes.even_more_recipes.revolution.cast_iron.RotaryKilnBlockEntity;
import com.more_recipes.even_more_recipes.revolution.steel.CncMillBlock;
import com.more_recipes.even_more_recipes.revolution.steel.CncMillBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Holder for Stage R5 Compressed (Blazesteel-graded) and Parallel (3-lane) variants.
 */
public final class RevolutionTiers {

    public static final Machine<ConeCrusherBlock, ConeCrusherBlockEntity> COMPRESSED_CONE_CRUSHER =
        WorkshopMachines.register("compressed_cone_crusher",
            p -> new ConeCrusherBlock(p) {
                @Override
                public BlockEntityType<? extends ConeCrusherBlockEntity> getBlockEntityType() {
                    return COMPRESSED_CONE_CRUSHER.type().get();
                }
            },
            ConeCrusherBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_BLACK));

    public static final Machine<RotaryKilnBlock, RotaryKilnBlockEntity> COMPRESSED_ROTARY_KILN =
        WorkshopMachines.register("compressed_rotary_kiln",
            p -> new RotaryKilnBlock(p) {
                @Override
                public BlockEntityType<? extends RotaryKilnBlockEntity> getBlockEntityType() {
                    return COMPRESSED_ROTARY_KILN.type().get();
                }
            },
            RotaryKilnBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_BLACK));

    public static final Machine<BallMillBlock, BallMillBlockEntity> COMPRESSED_BALL_MILL =
        WorkshopMachines.register("compressed_ball_mill",
            p -> new BallMillBlock(p) {
                @Override
                public BlockEntityType<? extends BallMillBlockEntity> getBlockEntityType() {
                    return COMPRESSED_BALL_MILL.type().get();
                }
            },
            BallMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_BLACK));

    public static final Machine<RollingMillBlock, RollingMillBlockEntity> COMPRESSED_ROLLING_MILL =
        WorkshopMachines.register("compressed_rolling_mill",
            p -> new RollingMillBlock(p) {
                @Override
                public BlockEntityType<? extends RollingMillBlockEntity> getBlockEntityType() {
                    return COMPRESSED_ROLLING_MILL.type().get();
                }
            },
            RollingMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_BLACK));

    public static final Machine<CncMillBlock, CncMillBlockEntity> COMPRESSED_CNC_MILL =
        WorkshopMachines.register("compressed_cnc_mill",
            p -> new CncMillBlock(p) {
                @Override
                public BlockEntityType<? extends CncMillBlockEntity> getBlockEntityType() {
                    return COMPRESSED_CNC_MILL.type().get();
                }
            },
            CncMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_BLACK));

    public static final Machine<RollingMillBlock, RollingMillBlockEntity> PARALLEL_ROLLING_MILL =
        WorkshopMachines.register("parallel_rolling_mill",
            p -> new RollingMillBlock(p) {
                @Override
                public BlockEntityType<? extends RollingMillBlockEntity> getBlockEntityType() {
                    return PARALLEL_ROLLING_MILL.type().get();
                }
            },
            RollingMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_PURPLE));

    public static final Machine<CncMillBlock, CncMillBlockEntity> PARALLEL_CNC_MILL =
        WorkshopMachines.register("parallel_cnc_mill",
            p -> new CncMillBlock(p) {
                @Override
                public BlockEntityType<? extends CncMillBlockEntity> getBlockEntityType() {
                    return PARALLEL_CNC_MILL.type().get();
                }
            },
            CncMillBlockEntity::new,
            WorkshopMachines.properties(MapColor.COLOR_PURPLE));

    private RevolutionTiers() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(COMPRESSED_CONE_CRUSHER.block(), ConeCrusherBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_ROTARY_KILN.block(), RotaryKilnBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_BALL_MILL.block(), BallMillBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_ROLLING_MILL.block(), RollingMillBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(COMPRESSED_CNC_MILL.block(), CncMillBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(PARALLEL_ROLLING_MILL.block(), RollingMillBlockEntity.STRESS_IMPACT * 3.0, false);
        WorkshopMachines.stress(PARALLEL_CNC_MILL.block(), CncMillBlockEntity.STRESS_IMPACT * 3.0, false);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_CONE_CRUSHER.type().get(), ConeCrusherBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_ROTARY_KILN.type().get(), RotaryKilnBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_BALL_MILL.type().get(), BallMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_ROLLING_MILL.type().get(), RollingMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COMPRESSED_ROLLING_MILL.type().get(), RollingMillBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_CNC_MILL.type().get(), CncMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARALLEL_ROLLING_MILL.type().get(), RollingMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PARALLEL_ROLLING_MILL.type().get(), RollingMillBlockEntity::getFluidHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARALLEL_CNC_MILL.type().get(), CncMillBlockEntity::getItemHandler);
    }

    public static List<ItemStack> tabItems() {
        return List.of(
            COMPRESSED_CONE_CRUSHER.stack(),
            COMPRESSED_ROTARY_KILN.stack(),
            COMPRESSED_BALL_MILL.stack(),
            COMPRESSED_ROLLING_MILL.stack(),
            COMPRESSED_CNC_MILL.stack(),
            PARALLEL_ROLLING_MILL.stack(),
            PARALLEL_CNC_MILL.stack()
        );
    }
}
