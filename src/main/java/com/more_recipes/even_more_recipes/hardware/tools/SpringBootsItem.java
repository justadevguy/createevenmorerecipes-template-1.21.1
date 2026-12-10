package com.more_recipes.even_more_recipes.hardware.tools;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

/**
 * Spring-loaded piston boots: absorb fall damage and boost sprinting jumps based on spring tier.
 */
public class SpringBootsItem extends ArmorItem {

    public enum Tier {
        IRON(0.50f, 0.14),
        STEEL(0.75f, 0.24),
        TITANIUM(0.95f, 0.34);

        public final float fallReduction;
        public final double jumpBoost;

        Tier(float fallReduction, double jumpBoost) {
            this.fallReduction = fallReduction;
            this.jumpBoost = jumpBoost;
        }
    }

    private final Tier springTier;

    public SpringBootsItem(Holder<ArmorMaterial> material, Tier springTier, Properties properties) {
        super(material, Type.BOOTS, properties);
        this.springTier = springTier;
    }

    public Tier springTier() {
        return springTier;
    }
}
