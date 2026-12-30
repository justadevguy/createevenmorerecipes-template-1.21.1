package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.arsenal.MachineItem;
import com.more_recipes.even_more_recipes.util.BlockKit;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registers every line of owned_table.py. */
public final class OwnedKit {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CreateEvenMoreRecipes.MODID);
    public static final Map<String, DeferredHolder<EntityType<?>, EntityType<KitMachine>>> MACHINES = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<Item, MachineItem>> KITS = new LinkedHashMap<>();
    public static final Map<String, BlockKit<KitGunBlock, KitGunBlockEntity>> GUNS = new LinkedHashMap<>();
    private static final Map<String, OwnedSpec> SPECS = new LinkedHashMap<>();
    public static final DeferredHolder<EntityType<?>, EntityType<KitShell>> SHELL = ENTITIES.register("kit_shell",
        () -> EntityType.Builder.<KitShell>of(KitShell::new, MobCategory.MISC).sized(0.3F, 0.3F).clientTrackingRange(8)
            .updateInterval(2).build("kit_shell"));

    static {
        for (OwnedSpec spec : GeneratedOwned.OWNED) {
            SPECS.put(spec.id(), spec);
            if (spec.gun()) {
                GUNS.put(spec.id(), BlockKit.block(spec.id(), p -> new KitGunBlock(p, spec), BlockBehaviour.Properties.of()
                        .mapColor(MapColor.METAL).strength(3.5F, 6.0F).sound(SoundType.METAL).noOcclusion())
                    .<KitGunBlockEntity>entity(KitGunBlockEntity::new).tab());
                continue;
            }
            DeferredHolder<EntityType<?>, EntityType<KitMachine>> type = ENTITIES.register(spec.id(),
                () -> EntityType.Builder.of(KitMachine::new, MobCategory.MISC).sized(spec.width(), spec.height())
                    .clientTrackingRange(8).build(spec.id()));
            MACHINES.put(spec.id(), type);
            KITS.put(spec.id(), ITEMS.register(spec.id(), () -> new MachineItem(new Item.Properties().stacksTo(1), type)));
        }
    }

    private OwnedKit() {
    }

    /** By registry path: an entity type knows its own id before anything else of the machine exists. */
    static OwnedSpec spec(EntityType<?> type) {
        return SPECS.get(EntityType.getKey(type).getPath());
    }

    static OwnedSpec spec(String id) {
        return SPECS.get(id);
    }

    public static List<ItemStack> tabItems() {
        return new ArrayList<>(KITS.values().stream().map(kit -> new ItemStack(kit.get())).toList());
    }

    public static void register(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(OwnedKit::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        MACHINES.forEach((id, type) -> {
            OwnedSpec spec = SPECS.get(id);
            event.put(type.get(), TamableAnimal.createMobAttributes().add(Attributes.MAX_HEALTH, spec.health())
                .add(Attributes.ARMOR, spec.armor()).add(Attributes.ATTACK_DAMAGE, spec.damage())
                .add(Attributes.MOVEMENT_SPEED, spec.speed()).add(Attributes.FOLLOW_RANGE, Math.max(24, spec.range()))
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.STEP_HEIGHT, 1.0).build());
        });
    }
}
