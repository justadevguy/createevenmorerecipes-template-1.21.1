package com.more_recipes.even_more_recipes.workshop.vacuum;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.simibubi.create.AllItems;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on an Andesite, Brass or Galvanized Item Vacuum shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: the pull radius, how many of the buffer slots are used and the stored experience;</li>
 * <li>Radius: a single line ("Radius 4.5 blocks", or the RPM it needs);</li>
 * <li>Buffer: the slots used and the stored experience.</li>
 * </ul>
 * Stored experience counts the Experience Nuggets in the buffer (3 points each) and the points not yet worth a nugget.
 */
public class ItemVacuumDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.item_vacuum.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ItemVacuumBlockEntity vacuum))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(radius(vacuum));
        if (mode != 1) {
            int used = 0;
            int nuggets = 0;
            int slots = vacuum.buffer.getSlots();
            for (int slot = 0; slot < slots; slot++) {
                ItemStack stack = vacuum.buffer.getStackInSlot(slot);
                if (stack.isEmpty())
                    continue;
                used++;
                if (stack.is(AllItems.EXP_NUGGET.get()))
                    nuggets += stack.getCount();
            }
            lines.add(Component.translatable(KEY + "buffer", used, slots));
            lines.add(Component.translatable(KEY + "xp",
                nuggets * ItemVacuumBlockEntity.XP_PER_NUGGET + vacuum.storedXp()));
        }
        return lines;
    }

    private static MutableComponent radius(ItemVacuumBlockEntity vacuum) {
        float rpm = Math.abs(vacuum.getSpeed());
        if (rpm < ItemVacuumBlockEntity.MIN_RPM)
            return Component.translatable(KEY + "too_slow", (int) ItemVacuumBlockEntity.MIN_RPM);
        return Component.translatable(KEY + "radius",
            String.format(Locale.ROOT, "%.1f", vacuum.radiusFor(vacuum.getSpeed())));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine)
            return;
        builder.addSelectionScrollInput(0, 120, (si, label) -> si
            .forOptions(List.of(Component.translatable(KEY + "mode.all"), Component.translatable(KEY + "mode.radius"),
                Component.translatable(KEY + "mode.buffer")))
            .titled(Component.translatable(KEY + "mode")), "Mode");
    }
}
