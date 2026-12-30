package com.more_recipes.even_more_recipes.ownedkit;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.arsenal.WarGunBlockEntity;
import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class KitGunBlockEntity extends BlockEntity {
    private static final int[] RANGES = {10, 18, 26, 34, 42};
    private ItemStack shell = ItemStack.EMPTY;
    private int range = 1;
    private long ready;

    public KitGunBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private OwnedSpec spec() {
        return ((KitGunBlock) getBlockState().getBlock()).spec;
    }

    /** What a round does in this gun; null when the gun does not take it. */
    public OwnedSpec.Ammo ammo(ItemStack stack) {
        return stack.isEmpty() ? null : spec().ammo().get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    public ItemStack shell() {
        return shell;
    }

    public void load(Player player, ItemStack stack) {
        if (!shell.isEmpty()) {
            say(player, "loaded", shell.getHoverName());
            return;
        }
        shell = stack.copyWithCount(1);
        stack.consume(1, player);
        setChanged();
        say(player, "loaded", shell.getHoverName());
        level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 0.7F);
    }

    public void nextRange(Player player) {
        range = (range + 1) % RANGES.length;
        setChanged();
        say(player, "range", RANGES[range]);
    }

    public void fire(ServerLevel server, Player player) {
        OwnedSpec spec = spec();
        boolean lobbed = spec.lobbed();
        if (shell.isEmpty()) {
            say(player, "empty");
            return;
        }
        if (server.getGameTime() < ready) {
            say(player, "reloading");
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 velocity;
        if (lobbed) {
            double speed = WarGunBlockEntity.lobSpeed(RANGES[range]);
            velocity = flat.scale(speed * 0.5).add(0, speed * Math.sqrt(3) / 2, 0);
        } else {
            double pitch = Mth.clamp(Math.asin(look.y), -0.35, 0.6);
            velocity = flat.scale(Math.cos(pitch) * 2.4).add(0, Math.sin(pitch) * 2.4, 0);
        }
        Vec3 local = Vec3.atCenterOf(worldPosition).add(flat.x * 0.9, lobbed ? 0.9 : 0.35, flat.z * 0.9);
        Vec3 muzzle = SableCompat.toGlobal(server, worldPosition, local);
        KitShell shot = new KitShell(server, muzzle.x, muzzle.y, muzzle.z, spec.id(), spec.lobbed());
        shot.setItem(shell);
        shot.setOwner(player);
        shot.setDeltaMovement(velocity);
        server.addFreshEntity(shot);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, muzzle.x, muzzle.y, muzzle.z, 10, 0.15, 0.15, 0.15, 0.02);
        server.playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.BLOCKS, 2.0F,
            lobbed ? 0.6F : 0.8F);
        BlockState state = getBlockState();
        server.setBlockAndUpdate(worldPosition, state.setValue(HorizontalFacingBlock.FACING,
            Direction.getNearest(look.x, 0, look.z).getOpposite()));
        shell = ItemStack.EMPTY;
        ready = server.getGameTime() + spec.reload();
        setChanged();
    }

    /** The speed that, fired at 60 degrees, comes back to the muzzle's height about {@code distance} blocks away. */
    private static void say(Player player, String what, Object... args) {
        player.displayClientMessage(Component.translatable(CreateEvenMoreRecipes.MODID + ".war_gun." + what, args), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!shell.isEmpty())
            tag.put("shell", shell.save(registries));
        tag.putInt("range", range);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        shell = ItemStack.parseOptional(registries, tag.getCompound("shell"));
        range = Math.floorMod(tag.getInt("range"), RANGES.length);
    }
}
