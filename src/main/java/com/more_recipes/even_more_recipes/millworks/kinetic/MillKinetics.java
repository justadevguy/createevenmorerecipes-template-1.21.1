package com.more_recipes.even_more_recipes.millworks.kinetic;

import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCKS;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES;
import static com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.ITEMS;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Millworks M10 Kinetic: the Industrial Fan (Steel Encased Fan: 150% range, 2x processing, 2x stress), the Bronze Shaft
 * Bushing (a greased shaft that lowers its network's stress) and the Scissor Lift (a Steel base that raises what sits on
 * its platform 1 to 8 blocks as a contraption). See {@code guide/systems/millworks.md}. Hooked into
 * {@code Millworks} with one line per method.
 */
public final class MillKinetics {

    private static BlockBehaviour.Properties steel() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY).noOcclusion();
    }

    private static BlockBehaviour.Properties bronze() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_ORANGE).noOcclusion();
    }

    // ---- Industrial Fan --------------------------------------------------------------------------------------------

    public static final DeferredBlock<IndustrialFanBlock> INDUSTRIAL_FAN = BLOCKS.registerBlock(
        "industrial_fan", IndustrialFanBlock::new, steel());
    public static final DeferredItem<BlockItem> INDUSTRIAL_FAN_ITEM = ITEMS.registerSimpleBlockItem(INDUSTRIAL_FAN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialFanBlockEntity>> INDUSTRIAL_FAN_BE =
        BLOCK_ENTITY_TYPES.register("industrial_fan",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new IndustrialFanBlockEntity(MillKinetics.INDUSTRIAL_FAN_BE.get(), pos, state),
                INDUSTRIAL_FAN.get()).build(null));

    // ---- Bronze Shaft Bushing --------------------------------------------------------------------------------------

    public static final DeferredBlock<BronzeShaftBushingBlock> BRONZE_SHAFT_BUSHING = BLOCKS.registerBlock(
        "bronze_shaft_bushing", BronzeShaftBushingBlock::new, bronze());
    public static final DeferredItem<BlockItem> BRONZE_SHAFT_BUSHING_ITEM = ITEMS.registerSimpleBlockItem(BRONZE_SHAFT_BUSHING);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BronzeShaftBushingBlockEntity>> BRONZE_SHAFT_BUSHING_BE =
        BLOCK_ENTITY_TYPES.register("bronze_shaft_bushing",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new BronzeShaftBushingBlockEntity(MillKinetics.BRONZE_SHAFT_BUSHING_BE.get(), pos, state),
                BRONZE_SHAFT_BUSHING.get()).build(null));

    // ---- Scissor Lift ----------------------------------------------------------------------------------------------

    public static final DeferredBlock<ScissorLiftBlock> SCISSOR_LIFT = BLOCKS.registerBlock(
        "scissor_lift", ScissorLiftBlock::new, steel());
    public static final DeferredItem<BlockItem> SCISSOR_LIFT_ITEM = ITEMS.registerSimpleBlockItem(SCISSOR_LIFT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScissorLiftBlockEntity>> SCISSOR_LIFT_BE =
        BLOCK_ENTITY_TYPES.register("scissor_lift",
            () -> BlockEntityType.Builder.of(
                (pos, state) -> new ScissorLiftBlockEntity(MillKinetics.SCISSOR_LIFT_BE.get(), pos, state),
                SCISSOR_LIFT.get()).build(null));

    /** Create's contraption type registry: what the lift carries is saved and sent to clients under this id. */
    public static final DeferredRegister<ContraptionType> CONTRAPTION_TYPES =
        DeferredRegister.create(CreateRegistries.CONTRAPTION_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<ContraptionType, ContraptionType> SCISSOR_LIFT_CONTRAPTION =
        CONTRAPTION_TYPES.register("scissor_lift", () -> new ContraptionType(ScissorLiftContraption::new));

    private MillKinetics() {}

    /** Loading the class registers the blocks, items and block entities. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        CONTRAPTION_TYPES.register(modEventBus);
    }

    /** In {@code enqueueWork}: the fan takes twice an Encased Fan's stress, the lift a Mechanical Piston's. */
    public static void commonSetup() {
        BlockStressValues.IMPACTS.register(INDUSTRIAL_FAN.get(),
            () -> BlockStressValues.getImpact(AllBlocks.ENCASED_FAN.get()) * IndustrialFans.STRESS_MULTIPLIER);
        BlockStressValues.IMPACTS.register(SCISSOR_LIFT.get(),
            () -> BlockStressValues.getImpact(AllBlocks.MECHANICAL_PISTON.get()));
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(INDUSTRIAL_FAN_ITEM.toStack());
        items.add(BRONZE_SHAFT_BUSHING_ITEM.toStack());
        items.add(SCISSOR_LIFT_ITEM.toStack());
        return items;
    }
}
