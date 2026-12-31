package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.ExpansionItems;
import com.more_recipes.even_more_recipes.pyro.Pyro;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Star Roller: Black Powder, a Colourant Salt and a shape item (none = small ball, Fire Charge = large ball, Gold Nugget = star,
 * a Creeper Head = creeper, Feather = burst) roll a firework star. Every other Colourant Salt colour in the slots is one more colour of
 * the star (it alternates), Glowstone Dust adds twinkle, a Diamond a trail, Soot fades the star to dark grey and Wood Ash to pale grey.
 */
public class StarRollerBlockEntity extends RollerBlockEntity {

    public static final MachineLayout LAYOUT = MachineLayout.items(9, 3);
    /** The colour of an undyed Colourant Salt. */
    public static final int PLAIN_SALT = 0xE8E4D8;
    public static final int SOOT_FADE = 0x2E2E2E;
    public static final int ASH_FADE = 0xC4C4C0;

    public StarRollerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return PyroFireworks.STAR_ROLLING;
    }

    @Override
    protected boolean isExtra(ItemStack stack) {
        return stack.is(PyroFireworks.COLOURANT_SALT) || stack.is(Items.GLOWSTONE_DUST) || stack.is(Items.DIAMOND) || stack.is(Pyro.SOOT)
            || stack.is(ExpansionItems.WOOD_ASH);
    }

    @Override
    protected ItemStack build(ItemStack template, List<ItemStack> inputs) {
        FireworkExplosion base = template.getOrDefault(DataComponents.FIREWORK_EXPLOSION, FireworkExplosion.DEFAULT);
        IntList colours = new IntArrayList();
        IntList fade = new IntArrayList();
        boolean trail = false, twinkle = false;
        for (ItemStack stack : inputs) {
            if (stack.is(PyroFireworks.COLOURANT_SALT)) {
                if (colours.size() < 4)
                    colours.add(DyedItemColor.getOrDefault(stack, PLAIN_SALT) & 0xFFFFFF);
            } else if (stack.is(Items.GLOWSTONE_DUST))
                twinkle = true;
            else if (stack.is(Items.DIAMOND))
                trail = true;
            else if (stack.is(Pyro.SOOT))
                fade.add(SOOT_FADE);
            else if (stack.is(ExpansionItems.WOOD_ASH))
                fade.add(ASH_FADE);
        }
        if (colours.isEmpty())
            colours.add(PLAIN_SALT);
        template.set(DataComponents.FIREWORK_EXPLOSION, new FireworkExplosion(base.shape(), colours, fade, trail, twinkle));
        return template;
    }
}
