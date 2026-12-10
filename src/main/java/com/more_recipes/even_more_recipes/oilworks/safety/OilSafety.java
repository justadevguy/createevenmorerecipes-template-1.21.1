package com.more_recipes.even_more_recipes.oilworks.safety;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Oil Works O1 safety mechanics: {@link VapourField} / Flash Fire, the Gas Detector and the vapour that open pipe ends
 * and leaks (called from {@code FluidDecay}) add. Spec: {@code guide/systems/oilworks.md}, "Safety mechanics".
 */
public final class OilSafety {
    public static final DeferredBlock<GasDetectorBlock> GAS_DETECTOR =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("gas_detector", GasDetectorBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5f, 6f)
                .sound(SoundType.COPPER));
    public static final DeferredItem<BlockItem> GAS_DETECTOR_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(GAS_DETECTOR);

    private static final TagKey<Fluid> FLARE = tag("flare_fuels");
    private static final TagKey<Fluid> JERRYCAN = tag("jerrycan_fuels");
    private static final TagKey<Fluid> LAMP = tag("lamp_gases");

    private OilSafety() {}

    private static TagKey<Fluid> tag(String name) {
        return TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, name));
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(VapourField::onLevelTick);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> VapourField.clearAll());
    }

    /** Mod constructor: registers the safety config of the active mod container. */
    public static void register() {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.COMMON, SafetyConfig.SPEC,
            "createevenmorerecipes-oilworks-safety.toml");
    }

    /** Open pipe ends spilling a flammable gas or toxic gas feed the vapour field every second. */
    public static void commonSetup() {
        OpenPipeEffectHandler flammable = (level, area, fluid) -> {
            if (level.getGameTime() % 20 != 0)
                return;
            deposit(level, BlockPos.containing(area.getCenter()), fluid, 400);
        };
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            // toxic gases already have a handler (FluidMechanics), which also calls deposit
            if (fluid.isGas() && fluid.has(ExpansionFluid.Flag.FLAMMABLE) && !fluid.has(ExpansionFluid.Flag.TOXIC))
                OpenPipeEffectHandler.REGISTRY.register(fluid.source().get(), flammable);
        }
    }

    public static List<ItemStack> tabItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(GAS_DETECTOR_ITEM.toStack());
        return items;
    }

    /** Whether the fluid burns: tagged as a flare / lamp / jerrycan fuel or flagged flammable. */
    public static boolean isFlammable(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        ExpansionFluid ef = FluidHazards.expansion(stack.getFluid());
        if (ef != null && ef.has(ExpansionFluid.Flag.FLAMMABLE))
            return true;
        return stack.is(FLARE) || stack.is(JERRYCAN) || stack.is(LAMP);
    }

    /**
     * A leak of {@code mb} millibuckets at the position. Flammable gases and liquids and toxic gases add to the
     * {@link VapourField} (one unit per 100 mB), where a Gas Detector reads it and Flash Fire may ignite it.
     */
    public static void deposit(Level level, BlockPos pos, FluidStack fluid, int mb) {
        if (level.isClientSide || fluid.isEmpty() || mb <= 0)
            return;
        float units = mb / 100f;
        VapourField field = VapourField.get(level);
        boolean gas = FluidHazards.isGas(fluid);
        if (isFlammable(fluid))
            field.add(gas ? VapourField.Kind.GAS : VapourField.Kind.LIQUID, pos, units);
        if (gas && FluidHazards.isToxic(fluid))
            field.add(VapourField.Kind.TOXIC, pos, units);
    }
}
