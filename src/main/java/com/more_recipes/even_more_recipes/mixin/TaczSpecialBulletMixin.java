package com.more_recipes.even_more_recipes.mixin;

import com.more_recipes.even_more_recipes.tacz.specialammo.GeneratedRounds;
import com.more_recipes.even_more_recipes.tacz.specialammo.SpecialAmmo;
import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A fired bullet is of the round in the gun: its look, armour ignore, pierce, fire, trail and knockback. */
@Mixin(value = EntityKineticBullet.class, remap = false)
public abstract class TaczSpecialBulletMixin {

    @Shadow
    private ResourceLocation ammoId;
    @Shadow
    private float armorIgnore;
    @Shadow
    private int pierce;
    @Shadow
    private boolean igniteEntity;
    @Shadow
    private int igniteEntityTime;
    @Shadow
    private boolean isTracerAmmo;
    @Shadow
    private float knockback;

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;"
        + "Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/resources/ResourceLocation;"
        + "Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/resources/ResourceLocation;Z"
        + "Lcom/tacz/guns/resource/pojo/data/gun/GunData;Lcom/tacz/guns/resource/pojo/data/gun/BulletData;)V", at = @At("TAIL"))
    private void createevenmorerecipes$loadedRound(EntityType<?> type, Level level, LivingEntity shooter, ItemStack gun,
        ResourceLocation ammo, ResourceLocation gunId, ResourceLocation display, boolean tracer, GunData gunData,
        BulletData bulletData, CallbackInfo ci) {
        if (SpecialAmmo.gunAmmo(gun) == null)
            return;
        ResourceLocation loaded = SpecialAmmo.loaded(gun);
        ammoId = loaded;
        GeneratedRounds.Round round = SpecialAmmo.round(loaded);
        if (round == null)
            return;
        armorIgnore = Mth.clamp(armorIgnore + round.armor(), 0, 1);
        pierce += round.pierce();
        knockback *= round.knockback();
        if (round.burnTicks() > 0) {
            igniteEntity = true;
            igniteEntityTime = round.burnTicks();
        }
        if (round.tracer())
            isTracerAmmo = true;
    }
}
