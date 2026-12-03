package com.more_recipes.even_more_recipes.tacz.ammo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The ammo line's items for every {@link CartridgeClass}: casing, in-progress pack (sequenced assembly), pack. */
public final class AmmoParts {

    public final Map<CartridgeClass, DeferredItem<Item>> casings = new EnumMap<>(CartridgeClass.class);
    public final Map<CartridgeClass, DeferredItem<SequencedAssemblyItem>> incompletePacks = new EnumMap<>(CartridgeClass.class);
    public final Map<CartridgeClass, DeferredItem<Item>> packs = new EnumMap<>(CartridgeClass.class);

    public AmmoParts(DeferredRegister.Items items) {
        for (CartridgeClass type : CartridgeClass.values()) {
            casings.put(type, items.registerSimpleItem(type.casing));
            // Like Create's incomplete items: one per stack, shows assembly progress.
            incompletePacks.put(type, items.registerItem(type.incompletePack(), SequencedAssemblyItem::new,
                new Item.Properties().stacksTo(1)));
            packs.put(type, items.registerSimpleItem(type.pack()));
        }
    }

    /** Items in creative-tab order (the in-progress items are left out, like Create's). */
    public List<DeferredItem<Item>> tabItems() {
        List<DeferredItem<Item>> list = new ArrayList<>();
        for (CartridgeClass type : CartridgeClass.values())
            list.add(casings.get(type));
        for (CartridgeClass type : CartridgeClass.values())
            list.add(packs.get(type));
        return list;
    }
}
