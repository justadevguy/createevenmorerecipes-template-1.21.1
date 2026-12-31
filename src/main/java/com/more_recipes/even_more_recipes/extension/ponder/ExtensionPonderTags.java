package com.more_recipes.even_more_recipes.extension.ponder;

import com.more_recipes.even_more_recipes.extension.ExtensionKind;
import com.more_recipes.even_more_recipes.extension.Extensions;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;

import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * The "Extensions" Ponder tag (its title and description are read by {@code tools/gen_ponder_lang.py}, so keep them as
 * plain string literals). Called from {@code KineticPonderTags.register}: the mod has one Ponder plugin.
 */
public final class ExtensionPonderTags {

    public static final ResourceLocation EXTENSIONS = KineticPonder.id("extensions");

    private ExtensionPonderTags() {}

    /** Every extension item that has a scene (all kinds but the fan, base and Thermal), then the Clutch and the Gauge. */
    public static String[] items() {
        java.util.List<String> items = new java.util.ArrayList<>();
        for (Extensions.Entry entry : Extensions.added())
            items.add(entry.id());
        items.add("extension_clutch");
        items.add("extension_gauge");
        return items.toArray(String[]::new);
    }

    public static void register(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(EXTENSIONS)
            .addToIndex()
            .item(Extensions.MACHINE.item().get(), true, false)
            .title("Extensions")
            .description("Blocks that bolt onto a machine and make it work faster from a shaft: one for each kind of machine, the Compressed Extension for five at once, the Clutch and the Gauge")
            .register();

        var extensions = helper.addToTag(EXTENSIONS);
        for (String item : items())
            extensions.add(KineticPonder.id(item));
    }

    /** The single-host extension ids (everything but the Compressed pair), for the scene registration. */
    public static ResourceLocation[] singleHostIds() {
        java.util.List<ResourceLocation> ids = new java.util.ArrayList<>();
        for (Extensions.Entry entry : Extensions.added())
            if (entry.kind() != ExtensionKind.COMPRESSED)
                ids.add(KineticPonder.id(entry.id()));
        return ids.toArray(ResourceLocation[]::new);
    }
}
