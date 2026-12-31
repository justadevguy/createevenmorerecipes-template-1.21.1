package com.more_recipes.even_more_recipes.steelvariants;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.FrontierTier;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrusherBlock;
import com.more_recipes.even_more_recipes.frontier.jaw_crusher.JawCrusherBlockEntity;
import com.more_recipes.even_more_recipes.revolution.cast_iron.BallMillBlock;
import com.more_recipes.even_more_recipes.revolution.cast_iron.BallMillBlockEntity;
import com.more_recipes.even_more_recipes.transport.TransportTier;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteBlock;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteBlockEntity;
import com.more_recipes.even_more_recipes.transport.chute.TierChuteItem;
import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.more_recipes.even_more_recipes.trades.TradeBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

import com.simibubi.create.api.behaviour.display.DisplaySource;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** Steel Variants, chat 6: the White Iron grinding and crushing machines and the bulk chute. */
public final class WhiteIron {

    public static final WorkshopRecipeType SHOT_BLASTING = WorkshopRecipeType.create("shot_blasting", ShotBlastingRecipe::new);

    public static final double SHOT_BLASTER_STRESS = 6;
    public static final double JAW_CRUSHER_STRESS = 8;
    /** Items the White Iron Bulk Chute takes per extraction. */
    public static final int BULK_CHUTE_EXTRACT = 64;

    public static final Machine<BallMillBlock, BallMillBlockEntity> BALL_MILL = ballMill("white_iron_ball_mill", false);
    public static final Machine<BallMillBlock, BallMillBlockEntity> COMPRESSED_BALL_MILL =
        ballMill("compressed_white_iron_ball_mill", true);

    public static final Machine<JawCrusherBlock, JawCrusherBlockEntity> JAW_CRUSHER = WorkshopMachines.register(
        "white_iron_jaw_crusher",
        p -> new JawCrusherBlock(p, FrontierTier.BASE) {
            @Override
            public BlockEntityType<? extends JawCrusherBlockEntity> getBlockEntityType() {
                return WhiteIron.JAW_CRUSHER.type().get();
            }
        },
        WhiteIronJawCrusherBlockEntity::new, WorkshopMachines.properties(MapColor.QUARTZ));

    public static final Machine<TradeBlock, ShotBlasterBlockEntity> SHOT_BLASTER = WorkshopMachines.register("shot_blaster",
        p -> new TradeBlock(p, () -> WhiteIron.SHOT_BLASTER.type().get()), ShotBlasterBlockEntity::new,
        WorkshopMachines.properties(MapColor.QUARTZ));

    public static final DeferredBlock<TierChuteBlock> BULK_CHUTE = CreateEvenMoreRecipes.BLOCKS.registerBlock(
        "white_iron_bulk_chute", p -> new TierChuteBlock(p, TransportTier.STEEL, WhiteIron::bulkChuteType),
        BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.QUARTZ).strength(6.0f, 12.0f)
            .requiresCorrectToolForDrops().noOcclusion());
    public static final DeferredItem<TierChuteItem> BULK_CHUTE_ITEM = CreateEvenMoreRecipes.ITEMS.registerItem(
        "white_iron_bulk_chute", p -> new TierChuteItem(BULK_CHUTE.get(), p));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TierChuteBlockEntity>> BULK_CHUTE_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("white_iron_bulk_chute", () -> BlockEntityType.Builder.<TierChuteBlockEntity>of(
            (pos, state) -> new TierChuteBlockEntity(WhiteIron.bulkChuteType(), pos, state, TransportTier.STEEL) {
                @Override
                protected int getExtractionAmount() {
                    return BULK_CHUTE_EXTRACT;
                }
            }, BULK_CHUTE.get()).build(null));

    static {
        WorkshopMachines.armPoint("white_iron_jaw_crusher", JAW_CRUSHER.block());
        WorkshopMachines.armPoint("shot_blaster", SHOT_BLASTER.block());
    }

    private WhiteIron() {}

    private static BlockEntityType<TierChuteBlockEntity> bulkChuteType() {
        return BULK_CHUTE_BE.get();
    }

    private static Machine<BallMillBlock, BallMillBlockEntity> ballMill(String id, boolean compressed) {
        return WorkshopMachines.register(id,
            p -> new BallMillBlock(p) {
                @Override
                public BlockEntityType<? extends BallMillBlockEntity> getBlockEntityType() {
                    return (compressed ? COMPRESSED_BALL_MILL : BALL_MILL).type().get();
                }
            },
            (type, pos, state) -> new WhiteIronBallMillBlockEntity(type, pos, state, compressed),
            WorkshopMachines.properties(MapColor.QUARTZ));
    }

    public static Item grindingBall() {
        return SteelVariants.PARTS.get(4).get();
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(BALL_MILL.block(), BallMillBlockEntity.STRESS_IMPACT, false);
        WorkshopMachines.stress(COMPRESSED_BALL_MILL.block(), BallMillBlockEntity.STRESS_IMPACT, true);
        WorkshopMachines.stress(JAW_CRUSHER.block(), JAW_CRUSHER_STRESS, false);
        WorkshopMachines.stress(SHOT_BLASTER.block(), SHOT_BLASTER_STRESS, false);
        DisplaySource.BY_BLOCK.add(JAW_CRUSHER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
        DisplaySource.BY_BLOCK.add(SHOT_BLASTER.block().get(), Workshop.MACHINE_DISPLAY_SOURCE.get());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BALL_MILL.type().get(), BallMillBlockEntity::getItemHandler);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPRESSED_BALL_MILL.type().get(),
            BallMillBlockEntity::getItemHandler);
        WorkshopMachineBlockEntity.registerCapabilities(event, JAW_CRUSHER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, SHOT_BLASTER.type().get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BULK_CHUTE_BE.get(), (be, side) -> be.handler());
    }

    public static List<ItemStack> tabItems() {
        return List.of(BALL_MILL.stack(), COMPRESSED_BALL_MILL.stack(), JAW_CRUSHER.stack(), SHOT_BLASTER.stack(),
            BULK_CHUTE_ITEM.toStack());
    }
}
