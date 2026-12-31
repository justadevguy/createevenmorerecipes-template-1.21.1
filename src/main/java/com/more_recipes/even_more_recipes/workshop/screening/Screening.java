package com.more_recipes.even_more_recipes.workshop.screening;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.Machine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/** Sifting Industry chat 5: the Deck Sifter and the Mesh Changer (the other screening machines come from the tables). */
public final class Screening {

    public static final Machine<DeckSifterBlock, DeckSifterBlockEntity> DECK_SIFTER = WorkshopMachines.register("deck_sifter",
        props -> new DeckSifterBlock(props, false),
        (type, pos, state) -> new DeckSifterBlockEntity(type, pos, state, false),
        WorkshopMachines.properties(MapColor.COLOR_ORANGE));

    public static final Machine<DeckSifterBlock, DeckSifterBlockEntity> COMPRESSED_DECK_SIFTER = WorkshopMachines.register(
        "compressed_deck_sifter",
        props -> new DeckSifterBlock(props, true),
        (type, pos, state) -> new DeckSifterBlockEntity(type, pos, state, true),
        WorkshopMachines.properties(MapColor.COLOR_BROWN));

    public static final BlockKit<MeshChangerBlock, MeshChangerBlockEntity> CHANGER = BlockKit.block("mesh_changer",
            MeshChangerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2f).sound(SoundType.WOOD)
                .noOcclusion())
        .<MeshChangerBlockEntity>entity(MeshChangerBlockEntity::new).items(changer -> changer.inventory).tab();

    public static final DeferredItem<TreasureMapItem> TREASURE_MAP = CreateEvenMoreRecipes.ITEMS.registerItem("treasure_map",
        TreasureMapItem::new, new Item.Properties().stacksTo(1));

    static {
        WorkshopMachines.armPoint("deck_sifter", DECK_SIFTER.block());
        WorkshopMachines.armPoint("compressed_deck_sifter", COMPRESSED_DECK_SIFTER.block());
    }

    private Screening() {}

    public static void init() {}

    public static void commonSetup() {
        WorkshopMachines.stress(DECK_SIFTER.block(), 8, false);
        WorkshopMachines.stress(COMPRESSED_DECK_SIFTER.block(), 8, true);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        WorkshopMachineBlockEntity.registerCapabilities(event, DECK_SIFTER.type().get());
        WorkshopMachineBlockEntity.registerCapabilities(event, COMPRESSED_DECK_SIFTER.type().get());
    }

    public static List<ItemStack> tabItems() {
        return List.of(DECK_SIFTER.stack(), COMPRESSED_DECK_SIFTER.stack(), TREASURE_MAP.toStack());
    }
}
