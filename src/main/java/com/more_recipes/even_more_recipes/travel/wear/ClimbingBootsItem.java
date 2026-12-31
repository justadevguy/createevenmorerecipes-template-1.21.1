package com.more_recipes.even_more_recipes.travel.wear;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import javax.annotation.Nullable;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.level.block.Block;

/** Boots that walk up walls: any wall, or only the blocks of one tag. The climbing itself is in {@link WearableTicks}. */
public class ClimbingBootsItem extends ArmorItem {

    final double speed;
    @Nullable
    final TagKey<Block> surfaces;

    public ClimbingBootsItem(double speed, @Nullable TagKey<Block> surfaces, Properties properties) {
        super(ArmorMaterials.IRON, Type.BOOTS, properties);
        this.speed = speed;
        this.surfaces = surfaces;
    }
}
