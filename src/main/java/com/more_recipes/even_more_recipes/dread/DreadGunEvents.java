package com.more_recipes.even_more_recipes.dread;

import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.List;

/** The Dread guns (tools/dread/gen_dread_guns.py): what their rounds hit withers. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class DreadGunEvents {

    private static final Set<String> GUN_IDS = Set.of("dread_longrifle", "dread_scattergun", "dread_repeater");

    /** The rounds and attachments of the same script: the recipe checker needs the ids as literals. */
    public static final List<String> AMMO_IDS = List.of("dread_30_06", "dread_12g", "dread_45acp");
    public static final List<String> ATTACHMENT_IDS = List.of("dread_scope", "dread_suppressor", "dread_choke");

    private DreadGunEvents() {}

    @SubscribeEvent
    public static void onHurt(EntityHurtByGunEvent.Post event) {
        ResourceLocation gun = event.getGunId();
        if (event.getLogicalSide().isServer() && event.getHurtEntity() instanceof LivingEntity target && gun != null
            && gun.getNamespace().equals(CreateEvenMoreRecipes.MODID) && GUN_IDS.contains(gun.getPath()))
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0), event.getAttacker());
    }
}
