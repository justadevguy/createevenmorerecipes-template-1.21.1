package com.more_recipes.even_more_recipes.arsenal;

import java.util.function.Supplier;

import net.minecraft.core.Direction;
import com.more_recipes.even_more_recipes.ownedkit.KitMachine;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Unfolds into a war machine that belongs to whoever placed it. */
public class MachineItem extends Item {
    private final Supplier<? extends EntityType<? extends OwnedMachine>> type;

    public MachineItem(Properties properties, Supplier<? extends EntityType<? extends OwnedMachine>> type) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel server))
            return InteractionResult.SUCCESS;
        OwnedMachine machine = type.get().create(server);
        if (machine == null)
            return InteractionResult.FAIL;
        Vec3 at = Vec3.atBottomCenterOf(context.getClickedPos().relative(context.getClickedFace()));
        // a turret used on the underside of a block hangs from it
        boolean hang = context.getClickedFace() == Direction.DOWN && machine instanceof KitMachine kit && kit.spec().kind().equals("turret");
        if (hang) {
            at = at.add(0, 1 - machine.getBbHeight(), 0);
            machine.setNoGravity(true);
        }
        machine.moveTo(at.x, at.y, at.z, player.getYRot() + 180, 0);
        if (!server.noCollision(machine))
            return InteractionResult.FAIL;
        machine.tame(player);
        CompoundTag tag = context.getItemInHand().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains("health"))
            machine.setHealth(tag.getFloat("health"));
        server.addFreshEntity(machine);
        context.getItemInHand().consume(1, player);
        server.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.NEUTRAL, 0.8F, 1.2F);
        return InteractionResult.CONSUME;
    }
}
