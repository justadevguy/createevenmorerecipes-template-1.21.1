package com.more_recipes.even_more_recipes.bitsbobs;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.stress.BlockStressValues;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Sprocket Chain Drives (Bits & Bobs chat 2): a toothed wheel on a shaft that is linked to other sprockets on the
 * same rotation axis by vanilla chains, up to a tier's range away in a straight line. Rotation passes through a chain at
 * the same speed and in the same direction (see {@link SprocketDriveBlockEntity}). Three tiers: Steel (range 8, 2 links,
 * 2 SU per RPM), Titanium (16, 3, 1.5), Carbon Steel (32, 4, 1). Different from the Rope Drive Pulley, which links two
 * pulleys in line along their shafts.
 */
public final class SprocketDrives {

    /** One tier: its item id, link range in blocks, links per sprocket and stress per RPM (copied by hand into lang and the guide). */
    public enum Tier {
        STEEL("sprocket_chain_drive", 8, 2, 2.0, MapColor.COLOR_GRAY),
        TITANIUM("titanium_sprocket_chain_drive", 16, 3, 1.5, MapColor.COLOR_LIGHT_BLUE),
        CARBON_STEEL("carbon_steel_sprocket_chain_drive", 32, 4, 1.0, MapColor.COLOR_BLACK);

        private final String id;
        private final int range;
        private final int maxLinks;
        private final double stress;
        private final MapColor colour;

        Tier(String id, int range, int maxLinks, double stress, MapColor colour) {
            this.id = id;
            this.range = range;
            this.maxLinks = maxLinks;
            this.stress = stress;
            this.colour = colour;
        }

        public String id() {
            return id;
        }

        /** Longest link, in blocks (a link joins two sprockets; the shorter range of the two applies). */
        public int range() {
            return range;
        }

        /** Links one sprocket of this tier can hold. */
        public int maxLinks() {
            return maxLinks;
        }

        /** Stress per RPM of one sprocket. */
        public double stress() {
            return stress;
        }
    }

    public record Drive(Tier tier, DeferredBlock<SprocketDriveBlock> block, DeferredItem<BlockItem> item,
                        DeferredHolder<BlockEntityType<?>, BlockEntityType<SprocketDriveBlockEntity>> type) {}

    /** Tier id -> drive, in tab order. */
    public static final Map<String, Drive> DRIVES = new LinkedHashMap<>();

    static {
        for (Tier tier : Tier.values()) {
            DeferredBlock<SprocketDriveBlock> block = CreateEvenMoreRecipes.BLOCKS.register(tier.id,
                () -> new SprocketDriveBlock(BlockBehaviour.Properties.of().mapColor(tier.colour).strength(3.5f, 6f)
                    .sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops(), tier));
            DeferredItem<BlockItem> item = CreateEvenMoreRecipes.ITEMS.register(tier.id,
                () -> new BlockItem(block.get(), new Item.Properties()));
            DeferredHolder<BlockEntityType<?>, BlockEntityType<SprocketDriveBlockEntity>> type =
                CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register(tier.id,
                    () -> BlockEntityType.Builder.of(
                        (pos, state) -> new SprocketDriveBlockEntity(DRIVES.get(tier.id).type().get(), pos, state, tier),
                        block.get()).build(null));
            DRIVES.put(tier.id, new Drive(tier, block, item, type));
        }
    }

    private SprocketDrives() {}

    /** Loading the class registers everything above. */
    public static void init() {}

    /** In {@code commonSetup}'s {@code enqueueWork}. */
    public static void commonSetup() {
        DRIVES.values().forEach(drive -> BlockStressValues.IMPACTS.register(drive.block().get(), drive.tier()::stress));
    }

    public static void tabItems(List<ItemStack> items) {
        DRIVES.values().forEach(drive -> items.add(drive.item().toStack()));
    }

    /** Chains one link of {@code distance} blocks costs (and gives back when it is cut): one per two blocks, rounded up. */
    public static int chainCost(int distance) {
        return (distance + 1) / 2;
    }
}
