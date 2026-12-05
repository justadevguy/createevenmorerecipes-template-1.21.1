package com.more_recipes.even_more_recipes.compressed_kinetics;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.Centrifuges;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.Autoclaves;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCells;
import com.more_recipes.even_more_recipes.parallel.ParallelMachines;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Lets the Mechanical Arm use the compressed machines. Create's arm point types match its own blocks by name, so we
 * register copies of them that match ours.
 */
public final class CompressedArmPoints {

    private static final DeferredRegister<ArmInteractionPointType> TYPES =
        DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, CreateEvenMoreRecipes.MODID);

    static {
        TYPES.register("compressed_millstone", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(CreateEvenMoreRecipes.COMPRESSED_MILLSTONE.get());
            }
        });
        TYPES.register("compressed_deployer", () -> new AllArmInteractionPointTypes.DeployerType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(CreateEvenMoreRecipes.COMPRESSED_DEPLOYER.get());
            }
        });
        // Parallel machines: every tier of the Parallel Deployer like Create's deployer; every Assembly
        // Station like a millstone (insert into it, take from it; its item handler decides what goes where).
        TYPES.register("parallel_deployer", () -> new AllArmInteractionPointTypes.DeployerType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(ParallelMachines.DEPLOYER.get());
            }
        });
        TYPES.register("routed_deployer", () -> new AllArmInteractionPointTypes.DeployerType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(ParallelMachines.ROUTED_DEPLOYER.get());
            }
        });
        TYPES.register("compressed_parallel_deployer", () -> new AllArmInteractionPointTypes.DeployerType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(ParallelMachines.COMPRESSED_DEPLOYER.get());
            }
        });
        TYPES.register("assembly_station", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(ParallelMachines.ASSEMBLY_STATION.get());
            }
        });
        TYPES.register("routed_assembly_station", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(ParallelMachines.ROUTED_ASSEMBLY_STATION.get());
            }
        });
        TYPES.register("compressed_assembly_station", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(ParallelMachines.COMPRESSED_ASSEMBLY_STATION.get());
            }
        });
        // Centrifuges: the arm takes results out of the output buffer.
        TYPES.register("centrifuge", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(Centrifuges.CENTRIFUGE.get());
            }
        });
        TYPES.register("compressed_centrifuge", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(Centrifuges.COMPRESSED_CENTRIFUGE.get());
            }
        });
        // Flotation Cells: the arm feeds the input slots and takes results out of the output buffer.
        TYPES.register("flotation_cell", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(FlotationCells.FLOTATION_CELL.get());
            }
        });
        TYPES.register("compressed_flotation_cell", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(FlotationCells.COMPRESSED_FLOTATION_CELL.get());
            }
        });
        // Autoclaves: the arm feeds the input slots and takes results out of the output buffer.
        TYPES.register("autoclave", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(Autoclaves.AUTOCLAVE.get());
            }
        });
        TYPES.register("compressed_autoclave", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(Autoclaves.COMPRESSED_AUTOCLAVE.get());
            }
        });
        // Kinetic tier: the arm feeds fuel into both Combustion Engines' item slot (insert only, nothing comes out).
        TYPES.register("combustion_engine", () -> new AllArmInteractionPointTypes.MillstoneType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(KineticTier.COMBUSTION_ENGINE.get()) || state.is(KineticTier.COMPRESSED_COMBUSTION_ENGINE.get());
            }
        });
        TYPES.register("compressed_crushing_wheels", () -> new AllArmInteractionPointTypes.CrushingWheelsType() {
            @Override
            public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
                return state.is(CreateEvenMoreRecipes.COMPRESSED_CRUSHING_WHEEL_CONTROLLER.get());
            }
        });
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }

    private CompressedArmPoints() {}
}
