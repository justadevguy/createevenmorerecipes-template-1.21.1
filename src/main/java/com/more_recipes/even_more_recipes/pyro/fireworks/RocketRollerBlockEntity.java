package com.more_recipes.even_more_recipes.pyro.fireworks;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Rocket Roller: Paper, Black Powder and a propellant (none = flight 1, Fuel Pellet = 2, Coal Brick = 3) roll a firework rocket;
 * Paper, a casing (Clay Ball, or a Brick with a Fuel Pellet / Coal Brick) and Black Powder roll an Aerial Shell I / II / III. Every
 * firework star in the other slots goes into the product, one star per slot per run (a rocket holds up to {@value #ROCKET_STARS}, a
 * shell its tier's number); more stars than the product holds and it does not start.
 */
public class RocketRollerBlockEntity extends RollerBlockEntity {

    public static final MachineLayout LAYOUT = MachineLayout.items(9, 3);
    public static final int ROCKET_STARS = 3;

    public RocketRollerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, LAYOUT);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return PyroFireworks.ROCKET_ROLLING;
    }

    private static boolean isStar(ItemStack stack) {
        return stack.is(Items.FIREWORK_STAR) && stack.has(DataComponents.FIREWORK_EXPLOSION);
    }

    /** How many stars the product holds: a shell its tier's number, a rocket {@value #ROCKET_STARS}. */
    private static int cap(ItemStack template) {
        return template.getItem() instanceof ShellItem shell ? shell.maxStars() : ROCKET_STARS;
    }

    @Override
    protected boolean isExtra(ItemStack stack) {
        return isStar(stack);
    }

    @Override
    protected boolean extrasAllowed(ItemStack template, List<ItemStack> extras) {
        return extras.size() <= cap(template);
    }

    @Override
    protected ItemStack build(ItemStack template, List<ItemStack> inputs) {
        Fireworks base = template.getOrDefault(DataComponents.FIREWORKS, new Fireworks(1, List.of()));
        List<FireworkExplosion> stars = new ArrayList<>();
        for (ItemStack stack : inputs)
            if (isStar(stack) && stars.size() < cap(template))
                stars.add(stack.get(DataComponents.FIREWORK_EXPLOSION));
        template.set(DataComponents.FIREWORKS, new Fireworks(base.flightDuration(), stars));
        return template;
    }
}
