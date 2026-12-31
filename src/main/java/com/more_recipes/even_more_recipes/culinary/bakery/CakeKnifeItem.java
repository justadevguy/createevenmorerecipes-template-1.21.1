package com.more_recipes.even_more_recipes.culinary.bakery;

import net.minecraft.world.item.Item;

/**
 * The Cake Knife: right click a placed {@link FlavorCakeBlock} with it to cut off one slice (the block does the work and damages the
 * knife). Cakes carried as items are cut into slices with a Mechanical Saw.
 */
public class CakeKnifeItem extends Item {
    public CakeKnifeItem(Properties properties) {
        super(properties);
    }
}
