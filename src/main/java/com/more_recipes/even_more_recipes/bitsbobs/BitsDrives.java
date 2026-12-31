package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Bits & Bobs chat 4: the Worm Drive (an inline 4:1 reduction that cannot be back-driven), the Screw Jack (a slow, cheap,
 * long Steel-piston variant) and the Fastener Deployer (a contraption actor that glues). Loading the class registers
 * everything; {@link BitsBobs} calls the hooks. See {@code guide/systems/bitsbobs.md}.
 */
public final class BitsDrives {

    /** The Screw Jack reaches this many times Create's extension pole limit (the Steel piston's is 2x). */
    public static final int JACK_REACH = 4;
    /** Stress per RPM of a Worm Drive. */
    public static final double WORM_STRESS = 2.0;

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion()
            .sound(SoundType.METAL);
    }

    public static final DeferredBlock<WormDriveBlock> WORM_DRIVE = CreateEvenMoreRecipes.BLOCKS.registerBlock("worm_drive",
        WormDriveBlock::new, steel());
    public static final DeferredItem<BlockItem> WORM_DRIVE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WORM_DRIVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WormDriveBlockEntity>> WORM_DRIVE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("worm_drive", () -> BlockEntityType.Builder.of(
            (pos, state) -> new WormDriveBlockEntity(BitsDrives.WORM_DRIVE_BE.get(), pos, state), WORM_DRIVE.get()).build(null));

    public static final DeferredBlock<ScrewJackBlock> SCREW_JACK = CreateEvenMoreRecipes.BLOCKS.registerBlock("screw_jack",
        ScrewJackBlock::new, steel());
    public static final DeferredItem<BlockItem> SCREW_JACK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SCREW_JACK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScrewJackBlockEntity>> SCREW_JACK_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("screw_jack", () -> BlockEntityType.Builder.of(
            (pos, state) -> new ScrewJackBlockEntity(BitsDrives.SCREW_JACK_BE.get(), pos, state), SCREW_JACK.get()).build(null));

    public static final DeferredBlock<FastenerDeployerBlock> FASTENER_DEPLOYER = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "fastener_deployer", FastenerDeployerBlock::new, steel());
    public static final DeferredItem<BlockItem> FASTENER_DEPLOYER_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(FASTENER_DEPLOYER);

    private BitsDrives() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}: stress values and the Fastener Deployer's contraption behaviour. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(WORM_DRIVE.get(), () -> WORM_STRESS);
        BlockStressValues.IMPACTS.register(SCREW_JACK.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PISTON.get()) * ScrewJackBlockEntity.STRESS_FACTOR);
        MovementBehaviour.REGISTRY.register(FASTENER_DEPLOYER.get(), new FastenerDeployerMovement());
        // Like Create's drill and saw (and our steel ones): a block stuck to the nozzle's face is not pulled into the contraption.
        com.simibubi.create.api.contraption.BlockMovementChecks.registerNotSupportiveCheck((state, direction) ->
            state.is(FASTENER_DEPLOYER.get()) && state.getValue(FastenerDeployerBlock.FACING) == direction
                ? com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult.SUCCESS
                : com.simibubi.create.api.contraption.BlockMovementChecks.CheckResult.PASS);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static void tabItems(List<ItemStack> items) {
        for (DeferredItem<? extends Item> item : List.of(WORM_DRIVE_ITEM, SCREW_JACK_ITEM, FASTENER_DEPLOYER_ITEM))
            items.add(item.toStack());
    }
}
