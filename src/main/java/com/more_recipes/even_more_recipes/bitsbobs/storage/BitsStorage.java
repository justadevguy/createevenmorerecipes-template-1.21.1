package com.more_recipes.even_more_recipes.bitsbobs.storage;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.bitsbobs.BitsBobs;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Bits & Bobs storage (chat 3), hooked from {@link BitsBobs}: the 48 part kegs (9 parts <-> 1 block: every form in iron and
 * steel, and the four soft parts), the Parts Hopper (a filtered, fast hopper that also tops up Nail Guns) and the Parts
 * Cabinet (36 slots that hold only parts and packs). See {@code guide/systems/bitsbobs.md}.
 */
public final class BitsStorage {

    /** The metals that have a keg for every form (see {@code forms.KEG_METALS}). */
    public static final List<String> KEG_METALS = List.of("iron", "steel");

    /** Parts and packs: what the hopper, the cabinet and the kegs' recipes take. */
    public static final TagKey<Item> HARDWARE_PARTS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "hardware_parts"));
    public static final TagKey<Item> PACKS = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "bits_bobs_packs"));

    private static final List<DeferredItem<BlockItem>> KEG_ITEMS = new ArrayList<>();

    private static final BlockBehaviour.Properties WOOD = BlockBehaviour.Properties.of()
        .mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD);
    private static final BlockBehaviour.Properties METAL = BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL).strength(3.0f, 6.0f).sound(SoundType.METAL).requiresCorrectToolForDrops();

    public static final DeferredBlock<PartsHopperBlock> PARTS_HOPPER = CreateEvenMoreRecipes.BLOCKS.registerBlock("parts_hopper",
        PartsHopperBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> PARTS_HOPPER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PARTS_HOPPER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PartsHopperBlockEntity>> PARTS_HOPPER_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parts_hopper", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PartsHopperBlockEntity(BitsStorage.PARTS_HOPPER_BE.get(), pos, state), PARTS_HOPPER.get()).build(null));

    public static final DeferredBlock<PartsCabinetBlock> PARTS_CABINET = CreateEvenMoreRecipes.BLOCKS.registerBlock("parts_cabinet",
        PartsCabinetBlock::new, METAL);
    public static final DeferredItem<BlockItem> PARTS_CABINET_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(PARTS_CABINET);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PartsCabinetBlockEntity>> PARTS_CABINET_BE =
        CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES.register("parts_cabinet", () -> BlockEntityType.Builder.of(
            (pos, state) -> new PartsCabinetBlockEntity(BitsStorage.PARTS_CABINET_BE.get(), pos, state), PARTS_CABINET.get()).build(null));

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<PartsCabinetMenu>> PARTS_CABINET_MENU = MENUS.register("parts_cabinet",
        () -> new MenuType<>((id, inv) -> new PartsCabinetMenu(id, inv, new PartsHandler(PartsCabinetBlockEntity.SLOTS)),
            FeatureFlags.DEFAULT_FLAGS));

    static {
        for (BitsBobs.Form form : BitsBobs.FORMS)
            for (String metal : KEG_METALS)
                keg(metal + "_" + form.id() + "_keg");
        for (String soft : BitsBobs.SOFT_IDS)
            keg(soft + "_keg");
    }

    private BitsStorage() {}

    private static void keg(String id) {
        DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(id, WOOD);
        KEG_ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
    }

    /** Loading the class adds the blocks, items and block entity types. */
    public static void init() {}

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARTS_HOPPER_BE.get(), (be, side) -> be.handler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARTS_CABINET_BE.get(), (be, side) -> be.handler());
    }

    /** Hopper, cabinet, then the kegs (by form, iron then steel, soft parts last). */
    public static void tabItems(List<ItemStack> items) {
        items.add(new ItemStack(PARTS_HOPPER_ITEM.get()));
        items.add(new ItemStack(PARTS_CABINET_ITEM.get()));
        KEG_ITEMS.forEach(item -> items.add(new ItemStack(item.get())));
    }

    /** Whether the hopper and the cabinet take this stack: a part (any `hardware_parts` member) or a pack. */
    public static boolean isStorable(ItemStack stack) {
        return stack.is(HARDWARE_PARTS) || stack.is(PACKS);
    }

    /** An item handler that holds only parts and packs (the same on both sides, so the menu predicts correctly). */
    public static class PartsHandler extends ItemStackHandler {

        private final Runnable onChange;

        public PartsHandler(int slots) {
            this(slots, () -> {});
        }

        public PartsHandler(int slots, Runnable onChange) {
            super(slots);
            this.onChange = onChange;
        }

        @Override
        protected void onContentsChanged(int slot) {
            onChange.run();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isStorable(stack);
        }
    }
}
