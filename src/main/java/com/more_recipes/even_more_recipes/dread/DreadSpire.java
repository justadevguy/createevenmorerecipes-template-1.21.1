package com.more_recipes.even_more_recipes.dread;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ruins.WarDrumBlockEntity;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredItem;

/** Dread Trials II chat 2: the Spire's seals, the endless Gauntlet, the Monitor and the Spire Chart. */
public final class DreadSpire {
    public static final Supplier<AttachmentType<CompoundTag>> RECORD = Dread.ATTACHMENTS.register("dread_gauntlet_record",
        () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC).copyOnDeath().build());

    public static final BlockKit<DreadSealBlock, WarDrumBlockEntity> SEAL = BlockKit.<DreadSealBlock>block("dread_seal",
            DreadSealBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(50.0F, 1200.0F)
                .sound(SoundType.DEEPSLATE).noOcclusion().noLootTable())
        .<WarDrumBlockEntity>entity(DreadSealBlockEntity::new).tab();

    public static final BlockKit<DreadGauntletBlock, WarDrumBlockEntity> GAUNTLET = BlockKit.<DreadGauntletBlock>block("dread_gauntlet",
            DreadGauntletBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(50.0F, 1200.0F)
                .sound(SoundType.DEEPSLATE).noOcclusion().noLootTable())
        .<WarDrumBlockEntity>entity(DreadGauntletBlockEntity::new).tab();

    public static final Supplier<DisplaySource> DISPLAY = DisplayKit.source("dread_monitor", DreadMonitorBlockEntity.class,
        DisplayKit.mode("status", DreadMonitorBlockEntity::lines));

    public static final BlockKit<DreadMonitorBlock, DreadMonitorBlockEntity> MONITOR = BlockKit.block("dread_monitor",
            DreadMonitorBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3.0F, 6.0F)
                .sound(SoundType.METAL))
        .entity(DreadMonitorBlockEntity::new).display(DISPLAY).tab();

    /** Dread Trials III chat 1: the gatehouse's way into the Sanctum, and back. */
    public static final BlockKit<DreadWaygateBlock, DreadWaygateBlockEntity> WAYGATE = BlockKit.block("dread_waygate",
            DreadWaygateBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(50.0F, 1200.0F)
                .sound(SoundType.DEEPSLATE).noOcclusion().noLootTable().lightLevel(state -> 10))
        .entity(DreadWaygateBlockEntity::new).tab();

    public static final DeferredItem<DreadChartItem> CHART = CreateEvenMoreRecipes.ITEMS.register("spire_chart",
        () -> new DreadChartItem(new Item.Properties().stacksTo(16), "dread_spire", "spire_chart"));

    /** Chat 3: the way down to the Dread Rift. */
    public static final DeferredItem<DreadChartItem> RIFT_CHART = CreateEvenMoreRecipes.ITEMS.register("rift_chart",
        () -> new DreadChartItem(new Item.Properties().stacksTo(16), "dread_rift", "rift_chart"));

    /** Dread Trials III chat 3: the ways to the surface incursions. */
    public static final DeferredItem<DreadChartItem> GATEHOUSE_CHART = CreateEvenMoreRecipes.ITEMS.register("gatehouse_chart",
        () -> new DreadChartItem(new Item.Properties().stacksTo(16), "dread_gatehouse", "gatehouse_chart"));

    public static final DeferredItem<DreadChartItem> INCURSION_CHART = CreateEvenMoreRecipes.ITEMS.register("incursion_chart",
        () -> new DreadChartItem(new Item.Properties().stacksTo(16), "dread_incursion", "incursion_chart"));

    /** Dread Trials III chat 4: the way to the Hollow King. */
    public static final DeferredItem<DreadChartItem> BASTION_CHART = CreateEvenMoreRecipes.ITEMS.register("bastion_chart",
        () -> new DreadChartItem(new Item.Properties().stacksTo(16), "dread_bastion", "bastion_chart"));

    private DreadSpire() {
    }

    /** From Dread.register: loads this class in time. */
    static void init() {
    }
}
