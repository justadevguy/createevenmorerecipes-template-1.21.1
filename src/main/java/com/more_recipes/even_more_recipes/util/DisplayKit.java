package com.more_recipes.even_more_recipes.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.workshop.Workshop;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Display Link sources without a class each. A source is its modes, each a name and the lines it shows:
 * <pre>{@code
 * public static final Supplier<DisplaySource> SOURCE = DisplayKit.source("peat_press", PeatPressBlockEntity.class,
 *     DisplayKit.mode("tank", be -> List.of(DisplayKit.tank(be.tank))),
 *     DisplayKit.mode("speed", be -> List.of(DisplayKit.rpm(be.getSpeed()))));
 * }</pre>
 * then {@code DisplayKit.attach(SOURCE, BLOCK)}, or {@code BlockKit...display(SOURCE)}. Lang keys: {@code createevenmorerecipes.display_source.<id>}
 * (its name) and, with two or more modes, {@code ....<id>.mode} and {@code ....<id>.mode.<mode>}. The lines below have their own text.
 */
public final class DisplayKit {

    private static final String KEY = "createevenmorerecipes.display_source.";
    private static final String LINE = KEY + "kit.";

    private record Attachment(Supplier<? extends DisplaySource> source, Supplier<? extends Block> block) {}

    private static final List<Attachment> ATTACHED = new ArrayList<>();

    /** One choice of the source's Mode setting; {@code lines} gets the block entity (or, in {@link #blockSource}, the context). */
    public record Mode<T>(String name, Function<? super T, List<MutableComponent>> lines) {}

    private DisplayKit() {}

    public static <T> Mode<T> mode(String name, Function<? super T, List<MutableComponent>> lines) {
        return new Mode<>(name, lines);
    }

    /** A source that reads a block entity of class {@code type}. Call it while the mod registers. */
    @SafeVarargs
    public static <T> DeferredHolder<DisplaySource, DisplaySource> source(String id, Class<T> type, Mode<T>... modes) {
        return register(id, context -> type.isInstance(context.getSourceBlockEntity()) ? type.cast(context.getSourceBlockEntity()) : null, modes);
    }

    /** A source for a block without a block entity: the lines get the whole context (level, source position). */
    @SafeVarargs
    public static DeferredHolder<DisplaySource, DisplaySource> blockSource(String id, Mode<DisplayLinkContext>... modes) {
        return register(id, context -> context, modes);
    }

    private static <T> DeferredHolder<DisplaySource, DisplaySource> register(String id, Function<DisplayLinkContext, T> subject, Mode<T>[] modes) {
        if (modes.length == 0)
            throw new IllegalArgumentException(id + ": a display source needs a mode");
        return Workshop.DISPLAY_SOURCES.register(id, () -> new Source<>(KEY + id + ".", subject, List.of(modes)));
    }

    /** Lets a Display Link on {@code block} use {@code source}. Call it while the mod registers. */
    public static void attach(Supplier<? extends DisplaySource> source, Supplier<? extends Block> block) {
        ATTACHED.add(new Attachment(source, block));
    }

    /** Common setup, inside {@code enqueueWork}. */
    public static void commonSetup() {
        for (Attachment attachment : ATTACHED)
            DisplaySource.BY_BLOCK.add(attachment.block().get(), attachment.source().get());
    }

    // Ready-made lines

    /** "Water 1500 / 4000 mB", or "Empty". */
    public static MutableComponent tank(FluidTank tank) {
        FluidStack fluid = tank.getFluid();
        return fluid.isEmpty() ? empty()
            : Component.translatable(LINE + "tank", fluid.getHoverName(), fluid.getAmount(), tank.getCapacity());
    }

    /** "75%". */
    public static MutableComponent percent(long part, long whole) {
        return Component.translatable(LINE + "percent", whole <= 0 ? 0 : part * 100 / whole);
    }

    /** "64 RPM", whatever the direction. */
    public static MutableComponent rpm(float speed) {
        return Component.translatable(LINE + "rpm", Math.round(Math.abs(speed)));
    }

    /** "12 s left". */
    public static MutableComponent timeLeft(int ticks) {
        return Component.translatable(LINE + "time_left", (ticks + 19) / 20);
    }

    /** "Signal 12". */
    public static MutableComponent signal(int power) {
        return Component.translatable(LINE + "signal", power);
    }

    public static MutableComponent running(boolean running) {
        return Component.translatable(LINE + (running ? "running" : "stopped"));
    }

    public static MutableComponent empty() {
        return Component.translatable(LINE + "empty");
    }

    private static final class Source<T> extends DisplaySource {

        private final String key;
        private final Function<DisplayLinkContext, T> subject;
        private final List<Mode<T>> modes;

        private Source(String key, Function<DisplayLinkContext, T> subject, List<Mode<T>> modes) {
            this.key = key;
            this.subject = subject;
            this.modes = modes;
        }

        @Override
        public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
            T read = subject.apply(context);
            if (read == null)
                return EMPTY;
            int mode = context.sourceConfig().getInt("Mode");
            return modes.get(mode >= 0 && mode < modes.size() ? mode : 0).lines().apply(read);
        }

        @Override
        public int getPassiveRefreshTicks() {
            return 20;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
            if (modes.size() > 1)
                DisplayModes.addModeInput(builder, isFirstLine, key, modes.stream().map(Mode::name).toArray(String[]::new));
        }
    }
}
