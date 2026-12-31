package com.more_recipes.even_more_recipes.mobkit;

import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Ravager;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the enemies of tools/tables/enemies_table.py (GeneratedMobs) and runs their powers from events. */
public final class MobKit {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CreateEvenMoreRecipes.MODID);
    private static final List<DeferredHolder<Item, DeferredSpawnEggItem>> EGGS = new ArrayList<>();
    public static final Map<String, DeferredHolder<EntityType<?>, EntityType<?>>> MOBS = new LinkedHashMap<>();
    private static final Map<EntityType<?>, MobSpec> SPECS = new IdentityHashMap<>();

    public static final DeferredHolder<EntityType<?>, EntityType<MobLob>> LOB = ENTITIES.register("mob_lob",
        () -> EntityType.Builder.<MobLob>of(MobLob::new, MobCategory.MISC).sized(0.25F, 0.25F)
            .clientTrackingRange(4).updateInterval(10).build("mob_lob"));

    static {
        for (MobSpec spec : GeneratedMobs.MOBS)
            add(spec);
    }

    private MobKit() {
    }

    private static void add(MobSpec spec) {
        DeferredHolder<EntityType<?>, EntityType<?>> type = ENTITIES.register(spec.id(), () -> {
            EntityType<?> built = builder(spec).clientTrackingRange(8).build(spec.id());
            SPECS.put(built, spec);
            return built;
        });
        MOBS.put(spec.id(), type);
        EGGS.add(ITEMS.register(spec.id() + "_spawn_egg", () -> new DeferredSpawnEggItem(MobKit.<Mob>typed(type),
            spec.shell(), spec.spots(), new Item.Properties())));
    }

    @SuppressWarnings("unchecked")
    private static <T extends Mob> Supplier<EntityType<T>> typed(DeferredHolder<EntityType<?>, EntityType<?>> type) {
        return () -> (EntityType<T>) type.get();
    }

    private static EntityType.Builder<?> builder(MobSpec spec) {
        return switch (spec.base()) {
            case "zombie" -> of(MobBases.Zombies::new, 0.6F, 1.95F);
            case "husk" -> of(MobBases.Husks::new, 0.6F, 1.95F);
            case "skeleton" -> of(MobBases.Skeletons::new, 0.6F, 1.99F);
            case "stray" -> of(MobBases.Strays::new, 0.6F, 1.99F);
            case "bogged" -> of(MobBases.Boggeds::new, 0.6F, 1.99F);
            case "spider" -> of(MobBases.Spiders::new, 1.4F, 0.9F);
            case "breeze" -> of(MobBases.Breezes::new, 0.6F, 1.77F);
            case "pillager" -> of(MobBases.Pillagers::new, 0.6F, 1.95F);
            case "vindicator" -> of(MobBases.Vindicators::new, 0.6F, 1.95F);
            case "caster" -> of(MobBases.Casters::new, 0.6F, 1.95F);
            case "illusioner" -> of(MobBases.Illusioners::new, 0.6F, 1.95F);
            case "ravager" -> of(MobBases.Ravagers::new, 1.95F, 2.2F);
            case "wolf" -> of(MobBases.Wolves::new, 0.6F, 0.85F);
            case "walker" -> of(MobBases.Walkers::new, 1.8F, 2.6F);
            case "body" -> {
                BodySpec body = GeneratedBodies.BODIES.get(spec.id());
                yield of(BodyEntity::new, body.width(), body.height());
            }
            case "colossus" -> of(ColossusEntity::new, 2.4F, 5.4F);
            case "turret" -> of(MobBases.Turrets::new, 0.9F, 1.3F);
            case "drone" -> of(MobBases.Drones::new, 0.8F, 0.6F);
            default -> throw new IllegalArgumentException(spec.base());
        };
    }

    private static <T extends Entity> EntityType.Builder<T> of(EntityType.EntityFactory<T> factory, float width, float height) {
        return EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height);
    }

    public static MobSpec spec(EntityType<?> type) {
        return SPECS.get(type);
    }

    public static List<Item> tabItems() {
        return EGGS.stream().<Item>map(DeferredHolder::get).toList();
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(MobKit::attributes);
        NeoForge.EVENT_BUS.addListener(MobPowers::onJoin);
        NeoForge.EVENT_BUS.addListener(MobPowers::onTick);
        NeoForge.EVENT_BUS.addListener(MobPowers::onExperience);
        NeoForge.EVENT_BUS.addListener(MobPowers::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(MobPowers::onDamaged);
        NeoForge.EVENT_BUS.addListener(MobPowers::onDeath);
        NeoForge.EVENT_BUS.addListener(MobPowers::onArrow);
        NeoForge.EVENT_BUS.addListener(MobPowers::onStartTracking);
        NeoForge.EVENT_BUS.addListener(MobPowers::onStopTracking);
        NeoForge.EVENT_BUS.addListener(MobPowers::onLeave);
    }

    @SuppressWarnings("unchecked")
    private static void attributes(EntityAttributeCreationEvent event) {
        for (MobSpec spec : GeneratedMobs.MOBS) {
            AttributeSupplier.Builder builder = switch (spec.base()) {
                case "zombie", "husk" -> Zombie.createAttributes();
                case "skeleton", "stray" -> AbstractSkeleton.createAttributes();
                case "bogged" -> Bogged.createAttributes();
                case "spider" -> Spider.createAttributes();
                case "breeze" -> Breeze.createAttributes();
                case "pillager" -> Pillager.createAttributes();
                case "vindicator" -> Vindicator.createAttributes();
                case "wolf" -> Wolf.createAttributes();
                case "illusioner" -> Illusioner.createAttributes();
                case "ravager" -> Ravager.createAttributes();
                case "walker", "colossus", "turret", "drone" -> Monster.createMonsterAttributes();
                default -> Evoker.createAttributes();
            };
            builder.add(Attributes.MAX_HEALTH, spec.health()).add(Attributes.ARMOR, spec.armor())
                .add(Attributes.KNOCKBACK_RESISTANCE, spec.knockback()).add(Attributes.SCALE, spec.scale());
            if (spec.speed() > 0)
                builder.add(Attributes.MOVEMENT_SPEED, spec.speed());
            if (spec.damage() > 0)
                builder.add(Attributes.ATTACK_DAMAGE, spec.damage());
            if (spec.boss() != null)
                builder.add(Attributes.FOLLOW_RANGE, 32.0);
            event.put((EntityType<? extends LivingEntity>) MOBS.get(spec.id()).get(), builder.build());
        }
    }
}
