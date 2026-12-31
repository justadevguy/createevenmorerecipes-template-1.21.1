package com.more_recipes.even_more_recipes.pyro.fireworks;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Launches an Aerial Shell: a vanilla firework rocket entity with the shell's {@code minecraft:fireworks} component, tagged
 * {@link #TAG} so that its burst hurts nobody ({@link #onIncomingDamage}). Shells fly straight up from the muzzle.
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class MortarShots {

    /** Entity tag of a rocket a mortar launched: its explosion damage is cancelled. */
    public static final String TAG = "createevenmorerecipes_mortar_shell";

    private MortarShots() {}

    /** Launches {@code shell} from the muzzle at {@code (x, y, z)} (server side). */
    public static void launch(ServerLevel level, double x, double y, double z, ItemStack shell) {
        ItemStack rocket = new ItemStack(Items.FIREWORK_ROCKET);
        rocket.set(DataComponents.FIREWORKS, shell.getOrDefault(DataComponents.FIREWORKS, new Fireworks(1, java.util.List.of())));
        FireworkRocketEntity entity = new FireworkRocketEntity(level, x, y, z, rocket);
        entity.addTag(TAG);
        level.addFreshEntity(entity);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 6, 0.08, 0.05, 0.08, 0.02);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 4, 0.06, 0.05, 0.06, 0.03);
        level.playSound(null, BlockPos.containing(x, y, z), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.5f, 1.8f);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof FireworkRocketEntity rocket && rocket.getTags().contains(TAG))
            event.setCanceled(true);
    }
}
