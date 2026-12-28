package com.more_recipes.even_more_recipes.ruins;

import java.util.ArrayList;
import java.util.List;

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
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(Ruins::attributes);
        NeoForge.EVENT_BUS.addListener(Ruins::friendlyFire);
        NeoForge.EVENT_BUS.addListener(Ruins::effects);
        NeoForge.EVENT_BUS.addListener(MireStalkerEntity::onArrowImpact);
    }

    public static List<Item> tabItems() {
        return EGGS.stream().<Item>map(DeferredHolder::get).toList();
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
}
