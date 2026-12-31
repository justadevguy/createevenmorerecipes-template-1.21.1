package com.more_recipes.even_more_recipes.gear;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.concurrent.atomic.AtomicBoolean;

/** Armour sets with a set bonus, one {@code ArmorSetKit.set(id, ArmorSetSpec...)} line each (tools/tables/armor_sets_table.py writes them). */
public final class ArmorSetKit {

    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, CreateEvenMoreRecipes.MODID);

    private static final List<ArmorItem.Type> TYPES = List.of(ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS);

    private static final List<DeferredItem<Piece>> ALL = new ArrayList<>();
    private static final AtomicBoolean RESISTS = new AtomicBoolean(), BLOCKS = new AtomicBoolean();

    private ArmorSetKit() {}

    /** One piece; the chestplate keeps the set's actions going, so nothing ticks for those who wear none. */
    private static final class Piece extends ArmorItem {

        private final ArmorSetSpec spec;

        private Piece(Holder<ArmorMaterial> material, Type type, Properties properties, ArmorSetSpec spec) {
            super(material, type, properties);
            this.spec = spec;
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            if (type == Type.CHESTPLATE && !spec.actions.isEmpty() && level instanceof ServerLevel server && entity.tickCount % 20 == 0
                && entity instanceof LivingEntity wearer && wearer.getItemBySlot(EquipmentSlot.CHEST) == stack && pieces(wearer, spec) == 4)
                spec.actions.forEach(action -> action.entity(server, wearer, wearer, wearer.position()));
        }
    }

    /** The four pieces {@code <id>_helmet}, {@code _chestplate}, {@code _leggings}, {@code _boots}. */
    public static void set(String id, ArmorSetSpec spec) {
        DeferredHolder<ArmorMaterial, ArmorMaterial> material = MATERIALS.register(id, () -> {
            Map<ArmorItem.Type, Integer> points = new EnumMap<>(ArmorItem.Type.class);
            for (int i = 0; i < TYPES.size(); i++)
                points.put(TYPES.get(i), spec.points[i]);
            points.put(ArmorItem.Type.BODY, spec.points[1]);
            return new ArmorMaterial(points, spec.enchant, SoundEvents.ARMOR_EQUIP_IRON, spec::repairWith,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, id))), spec.toughness, spec.knockback);
        });
        for (ArmorItem.Type type : TYPES)
            ALL.add(CreateEvenMoreRecipes.ITEMS.registerItem(id + "_" + type.getName(),
                props -> new Piece(material, type, props.durability(type.getDurability(spec.durability)), spec)));
        if (!spec.resists.isEmpty() && RESISTS.compareAndSet(false, true))
            NeoForge.EVENT_BUS.addListener(ArmorSetKit::onDamage);
        if (!spec.blocks.isEmpty() && BLOCKS.compareAndSet(false, true))
            NeoForge.EVENT_BUS.addListener(ArmorSetKit::onEffect);
    }

    private static int pieces(LivingEntity wearer, ArmorSetSpec spec) {
        int count = 0;
        for (ItemStack stack : wearer.getArmorSlots())
            if (stack.getItem() instanceof Piece piece && piece.spec == spec)
                count++;
        return count;
    }

    private static void onDamage(LivingIncomingDamageEvent event) {
        float left = 1;
        for (ItemStack stack : event.getEntity().getArmorSlots())
            if (stack.getItem() instanceof Piece piece)
                for (ArmorSetSpec.Resist resist : piece.spec.resists)
                    if (resist.matches(event.getSource()))
                        left -= resist.share() / 4;
        if (left <= 0)
            event.setCanceled(true);
        else if (left < 1)
            event.setAmount(event.getAmount() * left);
    }

    private static void onEffect(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance() == null || !(event.getEntity().getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof Piece piece))
            return;
        ResourceLocation effect = BuiltInRegistries.MOB_EFFECT.getKey(event.getEffectInstance().getEffect().value());
        if (piece.spec.blocks.contains(effect) && pieces(event.getEntity(), piece.spec) == 4)
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    public static void init(IEventBus modEventBus) {
        MATERIALS.register(modEventBus);
        GeneratedArmorSets.init();
    }

    public static List<ItemStack> tabItems() {
        return ALL.stream().map(DeferredItem::toStack).toList();
    }
}
