package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.world.item.BlockItem;
import com.more_recipes.even_more_recipes.util.BlockKit;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.SimpleTier;
import net.minecraft.world.item.Tier;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import com.more_recipes.even_more_recipes.util.device.DeviceBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** War Ruins (chat 1): the six enemies, their spawn eggs and the few rules they share. Art, loot and text: tools/ruins. */
public final class Ruins {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CreateEvenMoreRecipes.MODID);
    private static final List<DeferredHolder<Item, DeferredSpawnEggItem>> EGGS = new ArrayList<>();

    public static final DeferredHolder<EntityType<?>, EntityType<SapperEntity>> SAPPER =
        mob("sapper", EntityType.Builder.of(SapperEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F), 0x6B4A2B, 0xE0A020);
    public static final DeferredHolder<EntityType<?>, EntityType<BulwarkEntity>> BULWARK =
        mob("bulwark", EntityType.Builder.of(BulwarkEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F), 0x4A5058, 0xB03030);
    public static final DeferredHolder<EntityType<?>, EntityType<MireStalkerEntity>> MIRE_STALKER =
        mob("mire_stalker", EntityType.Builder.of(MireStalkerEntity::new, MobCategory.MONSTER).sized(0.6F, 1.99F), 0x3E4A2A, 0x9ACD32);
    public static final DeferredHolder<EntityType<?>, EntityType<SquallTrooperEntity>> SQUALL_TROOPER =
        mob("squall_trooper", EntityType.Builder.of(SquallTrooperEntity::new, MobCategory.MONSTER).sized(0.6F, 1.77F), 0x5B6E8C, 0xBFD8FF);
    public static final DeferredHolder<EntityType<?>, EntityType<ArtificerEntity>> FIELD_ARTIFICER =
        mob("field_artificer", EntityType.Builder.of(ArtificerEntity::new, MobCategory.MONSTER).sized(0.6F, 1.95F), 0x2F5D50, 0xD8A657);
    public static final DeferredHolder<EntityType<?>, EntityType<IronMarshalEntity>> IRON_MARSHAL =
        mob("iron_marshal", EntityType.Builder.of(IronMarshalEntity::new, MobCategory.MONSTER).sized(0.7F, 2.1F), 0x2B2B30, 0xD4AF37);

    public static final DeferredHolder<EntityType<?>, EntityType<SapperCharge>> SAPPER_CHARGE = ENTITIES.register("sapper_charge",
        () -> EntityType.Builder.<SapperCharge>of(SapperCharge::new, MobCategory.MISC).sized(0.25F, 0.25F)
            .clientTrackingRange(4).updateInterval(10).build("sapper_charge"));

    /** The centre of a wave arena; only ruins give it waves. */
    public static final BlockKit<WarDrumBlock, WarDrumBlockEntity> WAR_DRUM = BlockKit.block("war_drum", WarDrumBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(50.0F, 1200.0F).sound(SoundType.WOOD).noLootTable())
        .entity(WarDrumBlockEntity::new).tab();

    /** The drum of a Gauntlet Arena: a lever; its waves pay every fighter. */
    public static final BlockKit<GauntletLeverBlock, WarDrumBlockEntity> GAUNTLET_LEVER = BlockKit.block("gauntlet_lever",
            GauntletLeverBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(50.0F, 1200.0F)
                .sound(SoundType.COPPER).noOcclusion().noLootTable())
        .entity(WarDrumBlockEntity::new).tab();

    /** The lock of a Copper Bulb Vault: opens the bars when the lamps match. */
    public static final DeferredBlock<BulbLockBlock> BULB_LOCK = CreateEvenMoreRecipes.BLOCKS.registerBlock("bulb_lock",
        BulbLockBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(50.0F, 1200.0F).sound(SoundType.COPPER).noLootTable());

    public static final DeferredItem<BlockItem> BULB_LOCK_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(BULB_LOCK);

    public static final BlockKit<AlarmBellBlock, AlarmBellBlockEntity> ALARM_BELL = BlockKit.block("legion_alarm_bell", AlarmBellBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(4.0F, 6.0F).sound(SoundType.ANVIL).noOcclusion().noLootTable())
        .entity(AlarmBellBlockEntity::new).tab();
    public static final BlockKit<SiegeMortarBlock, SiegeMortarBlockEntity> SIEGE_MORTAR = BlockKit.block("siege_mortar", SiegeMortarBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(6.0F, 1200.0F).sound(SoundType.NETHERITE_BLOCK).noOcclusion().noLootTable())
        .entity(SiegeMortarBlockEntity::new).tab();
    // War Ruins II chat 3: sieges at home and their rewards
    public static final DeferredBlock<WarHornBlock> WAR_HORN = horn("war_horn", 0);
    public static final DeferredBlock<WarHornBlock> SIEGE_HORN = horn("siege_horn", 1);
    public static final DeferredBlock<WarHornBlock> DOOM_HORN = horn("doom_horn", 2);
    // War Ruins III chat 3: the Colossus, the factory assault and the sentry heads
    public static final DeferredBlock<WarHornBlock> COLOSSUS_BEACON = horn("colossus_beacon", 3);
    public static final DeferredBlock<AssaultChargeBlock> ASSAULT_CHARGE = CreateEvenMoreRecipes.BLOCKS.registerBlock("assault_charge",
        AssaultChargeBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(3.0F, 1200.0F)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> ASSAULT_CHARGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(ASSAULT_CHARGE);
    // War Ruins IV chat 3: the assault planted deep under the ground
    public static final DeferredBlock<AssaultChargeBlock> DEEP_CHARGE = CreateEvenMoreRecipes.BLOCKS.registerBlock("deep_charge",
        p -> new AssaultChargeBlock(p, 5), BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).strength(3.0F, 1200.0F)
            .sound(SoundType.METAL).noOcclusion());
    public static final DeferredItem<BlockItem> DEEP_CHARGE_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(DEEP_CHARGE);
    private static final DeferredRegister<BlockEntityType<?>> HORN_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SiegeHornBlockEntity>> HORN_ENTITY =
        HORN_ENTITIES.register("war_horn", () -> BlockEntityType.Builder
            .of(SiegeHornBlockEntity::new, WAR_HORN.get(), SIEGE_HORN.get(), DOOM_HORN.get(), COLOSSUS_BEACON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AssaultChargeBlockEntity>> CHARGE_ENTITY =
        HORN_ENTITIES.register("assault_charge", () -> BlockEntityType.Builder
            .of(AssaultChargeBlockEntity::new, ASSAULT_CHARGE.get(), DEEP_CHARGE.get()).build(null));

    public static final DeferredBlock<WarBannerBlock> WAR_BANNER = CreateEvenMoreRecipes.BLOCKS.registerBlock("war_banner",
        WarBannerBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(2.0F, 3.0F).sound(SoundType.WOOL).noOcclusion());
    public static final DeferredItem<BlockItem> WAR_BANNER_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(WAR_BANNER);

    public static final BlockKit<DeviceBlock<WarSentryBlockEntity>, WarSentryBlockEntity> WAR_SENTRY = BlockKit.block("war_sentry",
            p -> new DeviceBlock<>(p, WarSentryBlockEntity.class, () -> Ruins.WAR_SENTRY.type()),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion())
        .entity(WarSentryBlockEntity::new).device().tab();

    public static final BlockKit<DeviceBlock<WarSentryBlockEntity>, WarSentryBlockEntity> FLAME_SENTRY = BlockKit.block("flame_war_sentry",
            p -> new DeviceBlock<>(p, WarSentryBlockEntity.class, () -> Ruins.FLAME_SENTRY.type()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion())
        .entity(WarSentryBlockEntity::new).device().tab();

    public static final BlockKit<DeviceBlock<WarSentryBlockEntity>, WarSentryBlockEntity> ARC_SENTRY = BlockKit.block("arc_war_sentry",
            p -> new DeviceBlock<>(p, WarSentryBlockEntity.class, () -> Ruins.ARC_SENTRY.type()),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(4.0F, 6.0F).sound(SoundType.METAL).noOcclusion())
        .entity(WarSentryBlockEntity::new).device().tab();

    public static final DeferredHolder<Item, GrapnelItem> GRAPNEL = ITEMS.register("grapnel_launcher",
        () -> new GrapnelItem(new Item.Properties().durability(384)));

    private static DeferredBlock<WarHornBlock> horn(String id, int tier) {
        DeferredBlock<WarHornBlock> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, p -> new WarHornBlock(p, tier),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3.0F, 6.0F).sound(SoundType.COPPER).noOcclusion());
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    public static final DeferredRegister.Blocks PLAIN_BLOCKS = DeferredRegister.createBlocks(CreateEvenMoreRecipes.MODID);
    public static final DeferredBlock<AmmoDumpBlock> AMMO_DUMP = PLAIN_BLOCKS.registerBlock("ammo_dump", AmmoDumpBlock::new,
        BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(3.0F, 3.0F).sound(SoundType.WOOD).noLootTable());
    public static final DeferredHolder<Item, BlockItem> AMMO_DUMP_ITEM = ITEMS.register("ammo_dump",
        () -> new BlockItem(AMMO_DUMP.get(), new Item.Properties()));

    /** Diamond-grade, repaired with the plates the ruins give. */
    public static final Tier WARFORGED = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1900, 8.0F, 3.0F, 14,
        () -> Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "warforged_plate"))));
    public static final DeferredHolder<Item, SwordItem> CLEAVER = ITEMS.register("warforged_cleaver",
        () -> new SwordItem(WARFORGED, new Item.Properties().attributes(SwordItem.createAttributes(WARFORGED, 5, -3.0F))) {
            @Override
            public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), attacker);
                target.knockback(0.6, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
                return super.hurtEnemy(stack, target, attacker);
            }
        });

    private Ruins() {
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String name, EntityType.Builder<T> builder,
                                                                              int shell, int spots) {
        DeferredHolder<EntityType<?>, EntityType<T>> type =
            ENTITIES.register(name, () -> builder.clientTrackingRange(8).build(name));
        EGGS.add(ITEMS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, shell, spots, new Item.Properties())));
        return type;
    }

    public static void register(IEventBus modEventBus) {
        FrozenVaults.init();
        ENTITIES.register(modEventBus);
        PLAIN_BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        HORN_ENTITIES.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(SiegeHornBlockEntity::trample);
        NeoForge.EVENT_BUS.addListener(Ruins::readDossier);
        modEventBus.addListener(Ruins::attributes);
        NeoForge.EVENT_BUS.addListener(Ruins::friendlyFire);
        NeoForge.EVENT_BUS.addListener(Ruins::effects);
        NeoForge.EVENT_BUS.addListener(TrialRooms::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(MireStalkerEntity::onArrowImpact);
    }

    public static List<Item> tabItems() {
        return Stream.concat(Stream.concat(EGGS.stream().<Item>map(DeferredHolder::get), FrozenVaults.tabItems().stream()), Stream.of(CLEAVER.get(), AMMO_DUMP_ITEM.get(), BULB_LOCK_ITEM.get(), WAR_HORN.asItem(), SIEGE_HORN.asItem(), DOOM_HORN.asItem(),
            WAR_BANNER_ITEM.get(), COLOSSUS_BEACON.asItem(), ASSAULT_CHARGE_ITEM.get(), DEEP_CHARGE_ITEM.get(),
            GRAPNEL.get())).toList();
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SAPPER.get(), Pillager.createAttributes().add(Attributes.MAX_HEALTH, 28.0).build());
        event.put(BULWARK.get(), Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.ARMOR, 4.0)
            .add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
        event.put(MIRE_STALKER.get(), Bogged.createAttributes().add(Attributes.MAX_HEALTH, 24.0).build());
        event.put(SQUALL_TROOPER.get(), Breeze.createAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.ARMOR, 8.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.7).build());
        event.put(FIELD_ARTIFICER.get(), Evoker.createAttributes().add(Attributes.MAX_HEALTH, 30.0).build());
        event.put(IRON_MARSHAL.get(), Vindicator.createAttributes().add(Attributes.MAX_HEALTH, 150.0).add(Attributes.ARMOR, 8.0)
            .add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 32.0)
            .add(Attributes.SCALE, 1.3).build());
    }

    private static void friendlyFire(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof RuinEnemy && event.getSource().getEntity() instanceof RuinEnemy)
            event.setCanceled(true);
    }

    private static void effects(MobEffectEvent.Applicable event) {
        MobEffectInstance effect = event.getEffectInstance();
        if (effect != null && event.getEntity() instanceof RuinEnemy
            && (effect.is(MobEffects.POISON) || effect.is(MobEffects.CONFUSION)))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Awards an advancement whose criterion only code can meet. */
    public static void award(ServerPlayer player, String path) {
        AdvancementHolder advancement = player.server.getAdvancements()
            .get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path));
        if (advancement != null)
            advancement.value().criteria().keySet().forEach(criterion -> player.getAdvancements().award(advancement, criterion));
    }

    /** The nearest living survival player between min and max blocks of a block, or null. */
    static ServerPlayer nearestSurvivor(ServerLevel level, BlockPos pos, double min, double max) {
        Vec3 centre = SableCompat.toGlobal(level, pos, Vec3.atCenterOf(pos));
        ServerPlayer best = null;
        double closest = max * max;
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator())
                continue;
            double distance = SableCompat.distanceSqr(level, player.position(), centre);
            if (distance >= min * min && distance <= closest) {
                best = player;
                closest = distance;
            }
        }
        return best;
    }

    /** The five intel pieces make a War Dossier; reading it draws the map to the Warlord's Stronghold. */
    /** An item read to draw a map: the loot table that makes it, and what to say where there is nowhere to go. */
    private static final Map<String, String[]> MAP_READERS = Map.of(
        "war_dossier", new String[] {"ruins/stronghold_map", "createevenmorerecipes.ruins.no_stronghold"},
        "court_ledger", new String[] {"ruins/court_map", "createevenmorerecipes.ruins.no_court"},
        "command_map", new String[] {"ruins/command_map", "createevenmorerecipes.ruins.no_command"},
        "flight_map", new String[] {"ruins/flight_map", "createevenmorerecipes.ruins.no_flight"});

    private static void readDossier(PlayerInteractEvent.RightClickItem event) {
        ItemStack dossier = event.getItemStack();
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(dossier.getItem());
        String[] read = id.getNamespace().equals(CreateEvenMoreRecipes.MODID) ? MAP_READERS.get(id.getPath()) : null;
        if (read == null)
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level))
            return;
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, read[0])));
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, player.position()).create(LootContextParamSets.CHEST);
        List<ItemStack> maps = table.getRandomItems(params).stream().filter(stack -> stack.is(Items.FILLED_MAP)).toList();
        if (maps.isEmpty()) {
            player.displayClientMessage(Component.translatable(read[1]), true);
            return;
        }
        dossier.consume(1, player);
        maps.forEach(map -> {
            if (!player.addItem(map))
                player.drop(map, false);
        });
        level.playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
