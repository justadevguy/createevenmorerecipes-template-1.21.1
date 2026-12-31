package com.more_recipes.even_more_recipes.dread;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.minecraft.world.item.Tier;

/**
 * Dread (purple) trials, the third trial difficulty. A Dread Omen (from a Bottle of Dread) turns a vanilla trial spawner purple when the
 * holder walks up; a held Dread Key does the same for ominous vaults. The purple blocks are subclasses of the vanilla ones added to the
 * vanilla block entity types, so vanilla's spawner and vault logic (waves, omens, rewards, rendering) runs unchanged.
 * See guide/systems/purple-trials.md.
 */
public final class Dread {

    /** Dread Omen length: 30 minutes. */
    public static final int OMEN_TICKS = 36000;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CreateEvenMoreRecipes.MODID);
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<MobEffect, DreadOmenEffect> OMEN = EFFECTS.register("dread_omen", DreadOmenEffect::new);

    /** The vanilla block entity data of the block a Dread block replaced (on the Dread spawner and vault). */
    public static final Supplier<AttachmentType<CompoundTag>> ORIGINAL = ATTACHMENTS.register("dread_original",
        () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC).build());
    /** The Dread vault's looted players, kept on the vanilla vault while it is not purple. */
    public static final Supplier<AttachmentType<CompoundTag>> VAULT_MEMORY = ATTACHMENTS.register("dread_vault_memory",
        () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC).build());

    public static final Supplier<AttachmentType<CompoundTag>> PACTS = ATTACHMENTS.register("dread_pacts",
        () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC).build());

    public static final DeferredBlock<DreadAltarBlock> ALTAR = CreateEvenMoreRecipes.BLOCKS.register("dread_altar",
        () -> new DreadAltarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.ENCHANTING_TABLE).noOcclusion()));
    public static final DeferredItem<BlockItem> ALTAR_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ALTAR);
    public static final DeferredItem<DreadBottleItem> BOTTLE_2 = CreateEvenMoreRecipes.ITEMS.register("bottle_of_dread_2",
        () -> new DreadBottleItem(new Item.Properties().stacksTo(16), 1));
    public static final DeferredItem<DreadBottleItem> BOTTLE_3 = CreateEvenMoreRecipes.ITEMS.register("bottle_of_dread_3",
        () -> new DreadBottleItem(new Item.Properties().stacksTo(16), 2));

    public static final DeferredBlock<DreadSpawnerBlock> SPAWNER = CreateEvenMoreRecipes.BLOCKS.register("dread_trial_spawner",
        () -> new DreadSpawnerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TRIAL_SPAWNER)));
    public static final DeferredBlock<DreadVaultBlock> VAULT = CreateEvenMoreRecipes.BLOCKS.register("dread_vault",
        () -> new DreadVaultBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.VAULT)));
    public static final DeferredItem<BlockItem> SPAWNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(SPAWNER);
    public static final DeferredItem<BlockItem> VAULT_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(VAULT);
    public static final DeferredItem<DreadBottleItem> BOTTLE = CreateEvenMoreRecipes.ITEMS.register("bottle_of_dread",
        () -> new DreadBottleItem(new Item.Properties().stacksTo(16), 0));

    public static final DeferredItem<DreadChartItem> CHART = CreateEvenMoreRecipes.ITEMS.register("dread_chart",
        () -> new DreadChartItem(new Item.Properties().stacksTo(16), "dread_sanctum", "chart"));

    private static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<DreadGuardian>> GUARDIAN = ENTITIES.register("dread_guardian",
        () -> EntityType.Builder.<DreadGuardian>of(DreadGuardian::new, MobCategory.MONSTER).sized(0.7F, 2.4F).fireImmune()
            .clientTrackingRange(10).build("dread_guardian"));
    public static final DeferredItem<DeferredSpawnEggItem> GUARDIAN_EGG = CreateEvenMoreRecipes.ITEMS.register("dread_guardian_spawn_egg",
        () -> new DeferredSpawnEggItem(GUARDIAN, 0x1a0a2a, 0x9040d0, new Item.Properties()));

    public static final DeferredItem<DreadWardItem> WARD = CreateEvenMoreRecipes.ITEMS.register("dread_ward",
        () -> new DreadWardItem(DreadWardItem.Kind.PLAIN, new Item.Properties().stacksTo(16)));
    public static final List<DeferredItem<DreadWardItem>> STRONG_WARDS = Stream.of(DreadWardItem.Kind.GREATER,
            DreadWardItem.Kind.WIDE, DreadWardItem.Kind.BINDING)
        .map(kind -> CreateEvenMoreRecipes.ITEMS.register("dread_ward_" + kind.name().toLowerCase(Locale.ROOT),
            () -> new DreadWardItem(kind, new Item.Properties().stacksTo(16))))
        .toList();

    /** Netherite-level, faster and longer lasting; repaired with Dreadite. */
    public static final Tier DREADITE = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2400, 10.0F, 4.5F, 18,
        () -> Ingredient.of(ItemTags.create(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "gated/ingots/dreadite"))));

    public static final DeferredItem<SwordItem> SWORD = CreateEvenMoreRecipes.ITEMS.register("dreadite_sword",
        () -> new SwordItem(DREADITE, new Item.Properties().fireResistant()
            .attributes(SwordItem.createAttributes(DREADITE, 3, -2.4F))) {
            @Override
            public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), attacker);
                return super.hurtEnemy(stack, target, attacker);
            }
        });
    public static final DeferredItem<PickaxeItem> PICKAXE = CreateEvenMoreRecipes.ITEMS.register("dreadite_pickaxe",
        () -> new PickaxeItem(DREADITE, new Item.Properties().fireResistant()
            .attributes(PickaxeItem.createAttributes(DREADITE, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> AXE = CreateEvenMoreRecipes.ITEMS.register("dreadite_axe",
        () -> new AxeItem(DREADITE, new Item.Properties().fireResistant().attributes(AxeItem.createAttributes(DREADITE, 5.0F, -3.0F))));
    public static final DeferredItem<ShovelItem> SHOVEL = CreateEvenMoreRecipes.ITEMS.register("dreadite_shovel",
        () -> new ShovelItem(DREADITE, new Item.Properties().fireResistant()
            .attributes(ShovelItem.createAttributes(DREADITE, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> HOE = CreateEvenMoreRecipes.ITEMS.register("dreadite_hoe",
        () -> new HoeItem(DREADITE, new Item.Properties().fireResistant().attributes(HoeItem.createAttributes(DREADITE, -4.0F, 0.0F))));

    private Dread() {}

    public static void register(IEventBus modEventBus) {
        EFFECTS.register(modEventBus);
        ATTACHMENTS.register(modEventBus);
        ENTITIES.register(modEventBus);
        DreadSigils.COMPONENTS.register(modEventBus);
        DreadSpire.init();
        modEventBus.addListener((EntityAttributeCreationEvent event) ->
            event.put(GUARDIAN.get(), DreadGuardian.attributes().build()));
        modEventBus.addListener((BlockEntityTypeAddBlocksEvent event) -> {
            event.modify(BlockEntityType.TRIAL_SPAWNER, SPAWNER.get());
            event.modify(BlockEntityType.VAULT, VAULT.get());
        });
    }

    public static List<Item> tabItems() {
        return Stream.concat(Stream.of(SWORD.get(), PICKAXE.get(), AXE.get(), SHOVEL.get(), HOE.get(), WARD.get(), BOTTLE.get(), BOTTLE_2.get(), BOTTLE_3.get(), ALTAR_ITEM.get(), CHART.get(), DreadSpire.CHART.get(), DreadSpire.RIFT_CHART.get(), DreadSpire.GATEHOUSE_CHART.get(), DreadSpire.INCURSION_CHART.get(), DreadSpire.BASTION_CHART.get(), SPAWNER_ITEM.get(), VAULT_ITEM.get(), GUARDIAN_EGG.get()),
            STRONG_WARDS.stream().map(DeferredItem::get)).map(Item.class::cast).toList();
    }

    public static ResourceKey<LootTable> loot(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dread/" + name));
    }

    /** The key item of the Dread vault (plain item from tools/tables/items_table.py). */
    public static Item key() {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "dread_key"));
    }

    public static class DreadOmenEffect extends MobEffect {
        public DreadOmenEffect() {
            super(MobEffectCategory.NEUTRAL, 0x8A2BE2);
        }
    }
}
