package com.more_recipes.even_more_recipes.linkkit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredItem;

/** Two-point links, one {@code LinkKit.link(...)} line each (tools/tables/links_table.py writes them). */
public final class LinkKit {

    static final String KEY = "createevenmorerecipes.link_kit.";

    /** What a Display Link on a fluid or item link shows (a redstone link would power the Display Link and stop it). */
    public static final Supplier<DisplaySource> DISPLAY = DisplayKit.source("link_kit", LinkEndBlockEntity.class,
        DisplayKit.mode("status", LinkEndBlockEntity::statusLines));

    private static final List<BlockKit<LinkEndBlock, LinkEndBlockEntity>> ALL = new ArrayList<>();
    private static final List<DeferredItem<LinkLineItem>> LINES = new ArrayList<>();

    private LinkKit() {}

    /** The end block {@code id} and the line item {@code lineId}. */
    public static void link(String id, String lineId, LinkSpec spec, MapColor colour) {
        DeferredItem<LinkLineItem> line = CreateEvenMoreRecipes.ITEMS.registerItem(lineId, LinkLineItem::new);
        List<BlockKit<LinkEndBlock, LinkEndBlockEntity>> self = new ArrayList<>(1);
        BlockKit<LinkEndBlock, LinkEndBlockEntity> kit = BlockKit.block(id, props -> new LinkEndBlock(props, spec, line, () -> self.get(0).type()),
            WorkshopMachines.properties(colour).strength(3f, 6f).requiresCorrectToolForDrops().noOcclusion()).entity(LinkEndBlockEntity::new).tab();
        if (spec.carries() != LinkSpec.Carries.REDSTONE)
            kit.display(DISPLAY);
        self.add(kit);
        ALL.add(kit);
        LINES.add(line);
    }

    /** From the mod constructor, also with an empty table: {@link #DISPLAY} must register in time. */
    public static void init() {
        GeneratedLinks.init();
    }

    public static List<BlockKit<LinkEndBlock, LinkEndBlockEntity>> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static List<ItemStack> tabItems() {
        return LINES.stream().map(DeferredItem::toStack).toList();
    }
}
