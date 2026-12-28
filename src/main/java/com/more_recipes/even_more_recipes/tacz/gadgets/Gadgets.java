package com.more_recipes.even_more_recipes.tacz.gadgets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.tacz.ammo.CartridgeClass;
import com.more_recipes.even_more_recipes.tacz.guns.GeneratedGunMods;
import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.item.IGun;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import com.tacz.guns.api.item.attachment.AttachmentType;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The attachments that do something while the gun is held: rangefinder, designator, magnet grip and brass catcher.
 * Which attachment has which behaviour is {@link GeneratedGunMods#GADGETS} (the "gadget" key of the attachment table).
 * Everything runs on the server, so it needs no client code or packets.
 */
public final class Gadgets {
    private static final int RANGE = 256;
    private static final int MARK_RANGE = 128;
    private static final double MAGNET_REACH = 6;

    /** Paths of our attachments on the gun; empty for anything that is not a gun. */
    public static List<String> attachments(ItemStack gun) {
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null)
            return List.of();
        List<String> found = new ArrayList<>();
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE)
                continue;
            ResourceLocation id = iGun.getAttachmentId(gun, type);
            if (id.getNamespace().equals(CreateEvenMoreRecipes.MODID))
                found.add(id.getPath());
        }
        return found;
    }

    public static Set<String> gadgets(ItemStack gun) {
        Set<String> found = new HashSet<>();
        for (String id : attachments(gun)) {
            String gadget = GeneratedGunMods.GADGETS.get(id);
            if (gadget != null)
                found.add(gadget);
        }
        return found;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 4 != 0 || player.isSpectator())
            return;
        ItemStack gun = player.getMainHandItem();
        if (IGun.getIGunOrNull(gun) == null)
            return;
        Set<String> gadgets = gadgets(gun);
        if (gadgets.isEmpty())
            return;
        if (gadgets.contains("magnet") && !player.isShiftKeyDown())
            pull(player);
        if ((gadgets.contains("rangefinder") || gadgets.contains("designator")) && IGunOperator.fromLivingEntity(player).getSynIsAiming()) {
            if (gadgets.contains("rangefinder"))
                showRange(player);
            if (gadgets.contains("designator"))
                mark(player);
        }
    }

    /** Where the player looks: the first block or living thing within reach, or null. */
    public static @Nullable HitResult sight(ServerPlayer player, double reach) {
        Level level = player.level();
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(player.getLookAngle().scale(reach));
        BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double blockSqr = block.getType() == HitResult.Type.MISS ? reach * reach
            : SableCompat.distanceSqr(level, from, block.getLocation());
        Vec3 end = from.add(player.getLookAngle().scale(Math.sqrt(blockSqr)));
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player, from, end, new AABB(from, end).inflate(1),
            other -> other instanceof LivingEntity living && living.isAlive() && !other.isSpectator() && !other.isInvisible(), blockSqr);
        if (entity != null)
            return entity;
        return block.getType() == HitResult.Type.MISS ? null : block;
    }

    private static void showRange(ServerPlayer player) {
        HitResult hit = sight(player, RANGE);
        Component text = hit == null ? Component.translatable("createevenmorerecipes.gun.range_none", RANGE)
            : Component.translatable("createevenmorerecipes.gun.range",
                Math.round(Math.sqrt(SableCompat.distanceSqr(player.level(), player.getEyePosition(), hit.getLocation()))));
        player.displayClientMessage(text, true);
    }

    private static void mark(ServerPlayer player) {
        if (sight(player, MARK_RANGE) instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity target
            && !(target instanceof Player))
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false), player);
    }

    private static void pull(ServerPlayer player) {
        Vec3 centre = player.position().add(0, 0.6, 0);
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(MAGNET_REACH),
            item -> item.isAlive() && !item.hasPickUpDelay() && !item.getPersistentData().getBoolean("PreventRemoteMovement"))) {
            Vec3 toPlayer = centre.subtract(item.position());
            item.setDeltaMovement(toPlayer.normalize().scale(Math.min(0.45, toPlayer.length() * 0.3)));
            item.hasImpulse = true;
        }
    }

    public static void onFire(GunFireEvent event) {
        if (!event.getLogicalSide().isServer() || !(event.getShooter() instanceof ServerPlayer player) || player.isCreative())
            return;
        ItemStack gun = event.getGunItemStack();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null || iGun.useDummyAmmo(gun) || !gadgets(gun).contains("brass"))
            return;
        ItemStack casing = casing(SpecialAmmo.loaded(gun), player.getRandom());
        if (!casing.isEmpty())
            player.getInventory().placeItemBackInInventory(casing);
    }

    /** The casing one spent round gives back: about half of what making it took, never more. */
    public static ItemStack casing(ResourceLocation ammo, RandomSource random) {
        GeneratedGunMods.Casing casing = GeneratedGunMods.CASINGS.get(ammo.toString());
        if (casing == null)
            casing = GeneratedGunMods.CASINGS.get(SpecialAmmo.caliber(ammo).toString());
        if (casing == null || random.nextFloat() >= 0.5f / casing.rounds())
            return ItemStack.EMPTY;
        return new ItemStack(CreateEvenMoreRecipes.AMMO_PARTS.casings.get(CartridgeClass.valueOf(casing.type())).get());
    }

    private Gadgets() {}
}
