package com.more_recipes.even_more_recipes.trolley.kit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.trolley.RailTier;
import com.more_recipes.even_more_recipes.trolley.StationTier;
import com.more_recipes.even_more_recipes.trolley.TierStationBlockEntity;
import com.more_recipes.even_more_recipes.trolley.TrolleyItem;
import com.more_recipes.even_more_recipes.trolley.Trolleys;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredItem;

/** Loading stations, switches, control parts and trolleys as one line each: tools/tables/trolleys_table.py writes {@link GeneratedTrolleys}. */
public final class TrolleyKit {

    private static final List<DeferredItem<? extends TrolleyItem>> TROLLEYS = new ArrayList<>();

    private TrolleyKit() {}

    private static BlockBehaviour.Properties properties(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).sound(SoundType.COPPER).strength(2.0f, 6.0f).noOcclusion()
            .requiresCorrectToolForDrops();
    }

    public static void station(String id, int interval, int stacks, MapColor colour) {
        StationTier tier = new StationTier(interval, stacks);
        List<BlockKit<KitStationBlock, TierStationBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new KitStationBlock(props, tier, () -> self.get(0).type()), properties(colour))
            .entity(TierStationBlockEntity::new).tab().display(Trolleys.DISPLAY_SOURCE).display(Trolleys.ROUTE_SOURCE));
    }

    public static void sorter(String id, String rule, MapColor colour) {
        List<BlockKit<RuleSwitchBlock, RuleSwitchBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new RuleSwitchBlock(props, new CargoRule(rule), () -> self.get(0).type()),
            properties(colour)).entity(RuleSwitchBlockEntity::new).tab());
    }

    public static void control(String id, String rule, RuleControlBlock.Does does, MapColor colour) {
        List<BlockKit<RuleControlBlock, RuleControlBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new RuleControlBlock(props, new CargoRule(rule), does, () -> self.get(0).type()),
            properties(colour)).entity(RuleControlBlockEntity::new).tab());
    }

    public static void trolley(String id, int slots, RailTier minTier, float speed, String only) {
        TROLLEYS.add(CreateEvenMoreRecipes.ITEMS.registerItem(id,
            props -> new KitTrolleyItem(props, slots, minTier, speed, only)));
    }

    public static List<DeferredItem<? extends TrolleyItem>> trolleys() {
        return Collections.unmodifiableList(TROLLEYS);
    }

    public static void init() {
        GeneratedTrolleys.init();
    }
}
