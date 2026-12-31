package com.more_recipes.even_more_recipes.fluids.mechanics;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion F1 holder: the corrosion / gas / melting mechanics ({@link FluidDecay}, {@link CorrosionData}),
 * viscosity ({@link FluidViscosity}), the Pipe Patch and the scrap a burst block drops, and the open-pipe effects of
 * toxic gases. See {@code guide/systems/fluid-expansion.md}, "Mechanics".
 */
public final class FluidMechanics {

    /** Resets a block's corrosion: right-click a rusting or leaking pipe, pump, valve or tank. */
    public static final DeferredItem<Item> PIPE_PATCH = CreateEvenMoreRecipes.ITEMS.registerSimpleItem("pipe_patch");
    /** What a burst (corrosion stage 3) pipe, pump, valve or smart pipe drops. */
    public static final DeferredItem<Item> CORRODED_PIPE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("corroded_pipe");
    /** What a burst tank block drops. */
    public static final DeferredItem<Item> CORRODED_TANK_PLATE =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("corroded_tank_plate");

    private FluidMechanics() {}

    /** Mod constructor. */
    public static void init() {
        FluidDecay.active = true;
        NeoForge.EVENT_BUS.addListener(CorrosionData::onLevelTick);
        NeoForge.EVENT_BUS.addListener(CorrosionData::onBreak);
        NeoForge.EVENT_BUS.addListener(FluidMechanics::onRightClickBlock);
    }

    /** Common setup: toxic gases spilling out of an open pipe end poison living entities in the spill area. */
    public static void commonSetup() {
        OpenPipeEffectHandler toxic = (level, area, fluid) -> {
            if (level.getGameTime() % 20 != 0)
                return;
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area))
                entity.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
            // Oil Works: the spill also feeds the vapour field (flammable and toxic clouds)
            com.more_recipes.even_more_recipes.oilworks.safety.OilSafety.deposit(level, BlockPos.containing(area.getCenter()),
                fluid, 400);
        };
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            if (fluid.flags().contains(ExpansionFluid.Flag.TOXIC))
                OpenPipeEffectHandler.REGISTRY.register(fluid.source().get(), toxic);
        }
    }

    public static List<ItemStack> tabItems() {
        return List.of(PIPE_PATCH.toStack(), CORRODED_PIPE.toStack(), CORRODED_TANK_PLATE.toStack());
    }

    /** Items that work as a Pipe Patch (the Pipe Patch, Fluid Expansion III's PTFE Tape). */
    public static final net.minecraft.tags.TagKey<Item> PIPE_PATCHES = net.minecraft.tags.TagKey.create(
        net.minecraft.core.registries.Registries.ITEM,
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "pipe_patches"));

    /** The Pipe Patch: on a corroded fluid block it clears the corrosion; otherwise it says there is none. */
    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(PIPE_PATCHES))
            return;
        BlockPos pos = event.getPos();
        if (!FluidDecay.handles(event.getLevel().getBlockState(pos).getBlock()))
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (!(event.getLevel() instanceof ServerLevel level))
            return;
        Player player = event.getEntity();
        CorrosionData data = CorrosionData.get(level);
        int stage = data.stage(pos);
        if (stage <= 0) {
            player.displayClientMessage(Component.translatable("createevenmorerecipes.fluids.corrosion.none"), true);
            return;
        }
        data.clear(pos);
        if (!player.getAbilities().instabuild)
            stack.shrink(1);
        level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
        player.displayClientMessage(Component.translatable("createevenmorerecipes.fluids.corrosion.patched",
            Component.translatable("createevenmorerecipes.fluids.corrosion.stage." + stage)), true);
    }
}
