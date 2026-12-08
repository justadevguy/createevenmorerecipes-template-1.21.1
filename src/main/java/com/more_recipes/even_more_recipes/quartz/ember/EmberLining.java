package com.more_recipes.even_more_recipes.quartz.ember;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity.FuelType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The Ember Lining of a Create Blaze Burner (a data attachment on its block entity: present = lined, saved with it)
 * and the right-click handling of both Quartz Q11 fittings.
 * <ul>
 * <li>An Ember Lining used on a Create Blaze Burner (not an Extreme one) is fitted; an Ember Core used on an Extreme
 * Blaze Burner is fitted ({@link ExtremeBlazeBurnerBlockEntity#setEmberCore}). Sneaking with empty hands takes the
 * fitting out again.</li>
 * <li>Breaking the burner drops the fitting ({@link EmberLootModifier}).</li>
 * <li>A mixin calls {@link #skipBurn} where Create's {@code BlazeBurnerBlockEntity#tick} decrements
 * {@code remainingBurnTime}.</li>
 * </ul>
 */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID)
public final class EmberLining {

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateEvenMoreRecipes.MODID);

    /** Present on a Create Blaze Burner's block entity while it holds an Ember Lining. */
    public static final Supplier<AttachmentType<Boolean>> LINED = ATTACHMENTS.register("ember_lining",
        () -> AttachmentType.builder(() -> true).serialize(Codec.BOOL).build());

    private EmberLining() {}

    /** Called once from {@link Ember#register}. */
    static void register(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
    }

    /** True if this is a Create Blaze Burner (not the Extreme one) holding an Ember Lining. Cheap: called every tick. */
    public static boolean isLined(BlazeBurnerBlockEntity burner) {
        return !(burner instanceof ExtremeBlazeBurnerBlockEntity) && burner.hasData(LINED.get());
    }

    public static void setLined(BlazeBurnerBlockEntity burner, boolean lined) {
        if (lined == burner.hasData(LINED.get()))
            return;
        if (lined)
            burner.setData(LINED.get(), true);
        else
            burner.removeData(LINED.get());
        burner.setChanged();
    }

    /** True if this burner burns its fuel at half speed right now (lined, or an Extreme burner with a core while Ultra). */
    public static boolean halvesFuel(BlazeBurnerBlockEntity burner) {
        if (burner instanceof ExtremeBlazeBurnerBlockEntity extreme)
            return extreme.hasEmberCore() && extreme.getActiveFuel() == FuelType.SPECIAL;
        return burner.hasData(LINED.get());
    }

    /**
     * From the mixin, every server tick that would burn one tick of fuel: true on every other tick of a burner that
     * {@link #halvesFuel halves} its fuel, so the burn time drops half as fast.
     */
    public static boolean skipBurn(BlazeBurnerBlockEntity burner) {
        Level level = burner.getLevel();
        return level != null && (level.getGameTime() & 1L) == 1L && halvesFuel(burner);
    }

    // ---- Fitting and removing ---------------------------------------------------------------------------------------

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();

        boolean takeOut = event.getHand() == InteractionHand.MAIN_HAND && player.isShiftKeyDown()
            && player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
        boolean lining = stack.is(Ember.EMBER_LINING.get());
        boolean core = stack.is(Ember.EMBER_CORE.get());
        if (!takeOut && !lining && !core)
            return;
        if (!(level.getBlockEntity(pos) instanceof BlazeBurnerBlockEntity burner))
            return;
        ExtremeBlazeBurnerBlockEntity extreme = burner instanceof ExtremeBlazeBurnerBlockEntity e ? e : null;

        if (takeOut) {
            // The client cannot see the attachment (it is not synced), so only the server decides.
            if (level.isClientSide)
                return;
            ItemStack back;
            String message;
            if (extreme != null) {
                if (!extreme.hasEmberCore())
                    return;
                extreme.setEmberCore(false);
                back = new ItemStack(Ember.EMBER_CORE.get());
                message = "createevenmorerecipes.quartz.ember.core_removed";
            } else {
                if (!isLined(burner))
                    return;
                setLined(burner, false);
                back = new ItemStack(Ember.EMBER_LINING.get());
                message = "createevenmorerecipes.quartz.ember.lining_removed";
            }
            player.getInventory().placeItemBackInInventory(back);
            level.playSound(null, pos, SoundEvents.NETHER_BRICKS_BREAK, SoundSource.BLOCKS, 1, 1);
            player.displayClientMessage(Component.translatable(message), true);
            finish(event);
            return;
        }

        // The lining only fits a Create Blaze Burner, the core only an Extreme one: anything else is not ours.
        if (lining == (extreme != null))
            return;
        if (level.isClientSide) {
            finish(event);
            return;
        }
        boolean already = extreme != null ? extreme.hasEmberCore() : isLined(burner);
        if (already) {
            player.displayClientMessage(Component.translatable(extreme != null
                ? "createevenmorerecipes.quartz.ember.core_present"
                : "createevenmorerecipes.quartz.ember.lining_present"), true);
            finish(event);
            return;
        }
        if (extreme != null)
            extreme.setEmberCore(true);
        else
            setLined(burner, true);
        if (!player.hasInfiniteMaterials())
            stack.shrink(1);
        fittedEffects((ServerLevel) level, pos, extreme != null);
        player.displayClientMessage(Component.translatable(extreme != null
            ? "createevenmorerecipes.quartz.ember.core_fitted"
            : "createevenmorerecipes.quartz.ember.lining_fitted"), true);
        finish(event);
    }

    private static void finish(PlayerInteractEvent.RightClickBlock event) {
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static void fittedEffects(ServerLevel level, BlockPos pos, boolean core) {
        ParticleOptions particle = core ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME;
        level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 16, 0.25, 0.15, 0.25, 0.02);
        SoundEvent sound = core ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.NETHER_BRICKS_PLACE;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 1);
    }
}
