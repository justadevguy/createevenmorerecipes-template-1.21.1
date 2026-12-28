package com.more_recipes.even_more_recipes.ruins;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedCrossbowAttackGoal;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** A pillager that lobs short-fused charges instead of shooting a crossbow. */
public class SapperEntity extends Pillager implements RuinEnemy {
    public SapperEntity(EntityType<? extends SapperEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(goal -> goal instanceof RangedCrossbowAttackGoal);
        goalSelector.addGoal(3, new RangedAttackGoal(this, 1.0, 50, 12.0F));
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FIRE_CHARGE));
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    protected void enchantSpawnedWeapon(ServerLevelAccessor level, RandomSource random, DifficultyInstance difficulty) {
    }

    @Override
    public AbstractIllager.IllagerArmPose getArmPose() {
        return isAggressive() ? AbstractIllager.IllagerArmPose.ATTACKING : AbstractIllager.IllagerArmPose.NEUTRAL;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        SapperCharge charge = new SapperCharge(this, level());
        double x = target.getX() - getX();
        double z = target.getZ() - getZ();
        double y = target.getY(0.3) - charge.getY();
        charge.shoot(x, y + Math.sqrt(x * x + z * z) * 0.2, z, 0.9F, 6.0F);
        swing(InteractionHand.MAIN_HAND);
        playSound(SoundEvents.TNT_PRIMED, 1.0F, 1.4F);
        level().addFreshEntity(charge);
    }

    @Override
    public boolean canJoinRaid() {
        return false;
    }
}
