package com.more_recipes.even_more_recipes.extension;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fan_extension.FanExtensionBlockEntity;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.util.DisplayModes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on an Extension shows. Its Show setting picks one of:
 * <ul>
 * <li>Everything: the host it is on, its boost and the stage (1 to 3);</li>
 * <li>Boost only: "Boost x2";</li>
 * <li>Status only: "Boosting", "Stopped" or "Not attached".</li>
 * </ul>
 */
public class ExtensionDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.extension.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ExtensionBlockEntity extension))
            return EMPTY;
        int mode = context.sourceConfig().getInt("Mode");
        BlockEntity host = extension.host();
        List<MutableComponent> lines = new ArrayList<>();
        if (mode == 2) {
            lines.add(Component.translatable(KEY + (host == null ? "not_attached" : extension.getSpeed() == 0 ? "stopped" : "boosting")));
            return lines;
        }
        if (host == null) {
            lines.add(Component.translatable(KEY + "not_attached"));
            return lines;
        }
        lines.add(Component.translatable(KEY + "boost", boostText(extension)));
        if (mode == 0) {
            lines.add(extension instanceof CompressedExtensionBlockEntity compressed
                ? Component.translatable(KEY + "hosts", compressed.hosts().size(), CompressedExtensionBlockEntity.MAX_HOSTS)
                : Component.translatable(KEY + "host", host.getBlockState().getBlock().getName()));
            lines.add(Component.translatable(KEY + "stage", extension.getSpeed() == 0 ? 0 : extension.stage(),
                ExtensionBlockEntity.MAX_STAGE));
        }
        return lines;
    }

    /** "2", "1.5", "4.5": the fan's processing multiplier or the host's speed factor. */
    public static String boostText(ExtensionBlockEntity extension) {
        return extension instanceof FanExtensionBlockEntity fan ? String.valueOf(fan.getProcessingMultiplier())
            : Lubrications.formatFactor(extension.effect());
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "all", "boost", "status");
    }
}
