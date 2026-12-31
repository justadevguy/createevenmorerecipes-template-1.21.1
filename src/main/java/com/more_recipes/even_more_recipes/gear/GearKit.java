package com.more_recipes.even_more_recipes.gear;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Tools, sprayers, throwables and worn gear, one {@code GearKit.gear(id, GearSpec...)} line each (tools/tables/gear_table.py writes them). */
public final class GearKit {

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownGear>> THROWN = ENTITIES.register("thrown_gear",
        () -> EntityType.Builder.<ThrownGear>of(ThrownGear::new, MobCategory.MISC).sized(0.25f, 0.25f)
            .clientTrackingRange(4).updateInterval(10).build("thrown_gear"));

    private static final List<DeferredItem<GearItem>> ALL = new ArrayList<>();

    private GearKit() {}

    public static DeferredItem<GearItem> gear(String id, GearSpec spec) {
        DeferredItem<GearItem> item = CreateEvenMoreRecipes.ITEMS.registerItem(id,
            properties -> spec.slot != null ? new WornGearItem(properties, spec) : new GearItem(properties, spec));
        ALL.add(item);
        return item;
    }

    public static void init(IEventBus modEventBus) {
        ENTITIES.register(modEventBus);
        GeneratedGear.init();
        NeoForge.EVENT_BUS.addListener(GearKit::saveFromDeath);
    }

    /** A charm in either hand takes the place of one death: 2 hearts and its actions. The vanilla totem goes first. */
    private static void saveFromDeath(LivingDeathEvent event) {
        LivingEntity holder = event.getEntity();
        if (!(holder.level() instanceof ServerLevel server) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = holder.getItemInHand(hand);
            if (!(stack.getItem() instanceof GearItem gear) || gear.spec().use != GearSpec.Use.CHARM)
                continue;
            event.setCanceled(true);
            stack.shrink(1);
            holder.setHealth(4);
            holder.clearFire();
            gear.spec().actions.forEach(action -> action.entity(server, holder, holder, holder.position()));
            server.playSound(null, holder.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8f, 1.4f);
            server.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, holder.getX(), holder.getY(0.5), holder.getZ(), 40, 0.4, 0.7, 0.4, 0.3);
            return;
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (DeferredItem<GearItem> item : ALL) {
            GearSpec spec = item.get().spec();
            if (spec.fluid != null)
                event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new GearItem.Handler(stack, spec), item);
        }
    }

    public static List<ItemStack> tabItems() {
        return ALL.stream().map(DeferredItem::toStack).toList();
    }
}
