package com.more_recipes.even_more_recipes.fluids;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherBlockEntity;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtcherTiers;
import com.more_recipes.even_more_recipes.fluids.etcher.AcidEtchers;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectorBlock;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectorBlockEntity;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenInjectors;
import com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayerBlockEntity;
import com.more_recipes.even_more_recipes.fluids.sprayer.LiquidSprayers;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlockEntity;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbines;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Display Sources for Gas Turbine, Oxygen Injector, Liquid Sprayer, and Acid Etching Bath. */
public final class FluidUsesDisplaySources {

    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES =
        DeferredRegister.create(CreateRegistries.DISPLAY_SOURCE, CreateEvenMoreRecipes.MODID);

    public static final DeferredHolder<DisplaySource, TurbineSource> GAS_TURBINE =
        DISPLAY_SOURCES.register("gas_turbine", TurbineSource::new);
    public static final DeferredHolder<DisplaySource, InjectorSource> OXYGEN_INJECTOR =
        DISPLAY_SOURCES.register("oxygen_injector", InjectorSource::new);
    public static final DeferredHolder<DisplaySource, SprayerSource> LIQUID_SPRAYER =
        DISPLAY_SOURCES.register("liquid_sprayer", SprayerSource::new);
    public static final DeferredHolder<DisplaySource, EtcherSource> ACID_ETCHER =
        DISPLAY_SOURCES.register("acid_etcher", EtcherSource::new);

    private FluidUsesDisplaySources() {}

    static void register(IEventBus bus) {
        DISPLAY_SOURCES.register(bus);
    }

    static void commonSetup() {
        DisplaySource.BY_BLOCK.add(GasTurbines.GAS_TURBINE.get(), GAS_TURBINE.get());
        DisplaySource.BY_BLOCK.add(GasTurbines.COMPRESSED_GAS_TURBINE.get(), GAS_TURBINE.get());
        DisplaySource.BY_BLOCK.add(OxygenInjectors.OXYGEN_INJECTOR.get(), OXYGEN_INJECTOR.get());
        DisplaySource.BY_BLOCK.add(LiquidSprayers.LIQUID_SPRAYER.get(), LIQUID_SPRAYER.get());
        DisplaySource.BY_BLOCK.add(AcidEtchers.ACID_ETCHER.get(), ACID_ETCHER.get());
        DisplaySource.BY_BLOCK.add(AcidEtchers.COMPRESSED_ACID_ETCHER.get(), ACID_ETCHER.get());
        DisplaySource.BY_BLOCK.add(AcidEtcherTiers.PARALLEL.master().get(), ACID_ETCHER.get());
        DisplaySource.BY_BLOCK.add(AcidEtcherTiers.PARALLEL.lane().get(), ACID_ETCHER.get());
        DisplaySource.BY_BLOCK.add(AcidEtcherTiers.ROUTED.master().get(), ACID_ETCHER.get());
        DisplaySource.BY_BLOCK.add(AcidEtcherTiers.ROUTED.lane().get(), ACID_ETCHER.get());
    }

    public static final class TurbineSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof GasTurbineBlockEntity be))
                return EMPTY;
            String key = "createevenmorerecipes.fluids.gas_turbine.";
            MutableComponent status = be.currentRpm() > 0
                ? Component.translatable(key + "running")
                : Component.translatable(key + "idle");
            FluidStack fuel = be.fuelTank().getFluid();
            MutableComponent tank = Component.literal(fuel.isEmpty() ? "Fuel: Empty"
                : fuel.getHoverName().getString() + " " + fuel.getAmount() + " mB");
            return be.isBoosted()
                ? List.of(status, tank, Component.translatable(key + "oxygen_boost"))
                : List.of(status, tank);
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {}
    }

    public static final class InjectorSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof OxygenInjectorBlockEntity be))
                return EMPTY;
            boolean active = be.getBlockState().getValue(OxygenInjectorBlock.LIT);
            FluidStack ox = be.fluidHandler(null) != null ? be.fluidHandler(null).getFluidInTank(0) : FluidStack.EMPTY;
            return List.of(
                Component.translatable("createevenmorerecipes.fluids.oxygen_injector." + (active ? "injecting" : "idle")),
                Component.literal(ox.isEmpty() ? "Empty" : ox.getHoverName().getString() + " " + ox.getAmount() + " mB"));
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }
    }

    public static final class SprayerSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof LiquidSprayerBlockEntity be))
                return EMPTY;
            FluidStack f = be.fluidHandler(null) != null ? be.fluidHandler(null).getFluidInTank(0) : FluidStack.EMPTY;
            return List.of(
                Component.literal(f.isEmpty() ? "Empty" : f.getHoverName().getString() + " " + f.getAmount() + " mB"),
                Component.translatable("createevenmorerecipes.fluids.sprayer.dye", be.dyeColour().getName()));
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }
    }

    public static final class EtcherSource extends DisplaySource {
        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            if (!(context.getSourceBlockEntity() instanceof AcidEtcherBlockEntity be))
                return EMPTY;
            FluidStack f = be.fluidHandler().getFluidInTank(0);
            return List.of(Component.literal(f.isEmpty() ? "Acid: Empty"
                : f.getHoverName().getString() + " " + f.getAmount() + " mB"));
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }
    }
}
