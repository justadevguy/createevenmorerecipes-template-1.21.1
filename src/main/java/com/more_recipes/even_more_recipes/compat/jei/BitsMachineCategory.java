package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.bitsbobs.BitsBobs;
import com.more_recipes.even_more_recipes.bitsbobs.BitsRecipe;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeRegistration;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * JEI page of a Bits & Bobs machine (one category per machine, all the same layout): the stock on the left, an arrow
 * under the machine, the batch of parts on the right and the time at 16 RPM. Info pages:
 * {@code createevenmorerecipes.info.bitsbobs.<machine id>}.
 */
@ParametersAreNonnullByDefault
public class BitsMachineCategory extends CreateRecipeCategory<BitsRecipe> {

    private final String machineId;

    public BitsMachineCategory(Info<BitsRecipe> info, String machineId) {
        super(info);
        this.machineId = machineId;
    }

    /** The category of one machine id (`washer_punch`, ...), registered by {@link BitsBobsJEI}. */
    public static CreateRecipeCategory<BitsRecipe> create(String machineId, String typeName) {
        var machine = BitsBobs.MACHINES.get(machineId);
        var type = BitsBobs.recipeTypeOf(machineId);
        var builder = new CreateRecipeCategory.Builder<BitsRecipe>(BitsRecipe.class)
            .addTypedRecipes(type)
            .catalyst(machine.block()::get);
        var twin = BitsBobs.MACHINES.get("compressed_" + machineId);
        if (twin != null)
            builder.catalyst(twin.block()::get);
        return builder
            .itemIcon(machine.block().get())
            .emptyBackground(178, 78)
            .build(FabricationJEI.id(typeName), info -> new BitsMachineCategory(info, machineId));
    }

    @Override
    protected void setRecipe(IRecipeLayoutBuilder builder, BitsRecipe recipe, IFocusGroup focuses) {
        int i = 0;
        for (Map.Entry<Ingredient, Integer> entry : FlotationCategory.merged(recipe.getIngredients()).entrySet()) {
            List<ItemStack> stacks = new ArrayList<>();
            for (ItemStack stack : entry.getKey().getItems())
                stacks.add(stack.copyWithCount(entry.getValue()));
            builder.addSlot(RecipeIngredientRole.INPUT, 8 + (i % 4) * 19, 12 + (i / 4) * 19)
                .setBackground(getRenderedSlot(), -1, -1)
                .addItemStacks(stacks);
            i++;
        }
        List<ProcessingOutput> items = recipe.getRollableResults();
        for (int o = 0; o < items.size(); o++) {
            ProcessingOutput output = items.get(o);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 141, 31 + o * 19)
                .setBackground(getRenderedSlot(output), -1, -1)
                .addItemStack(output.getStack())
                .addRichTooltipCallback(addStochasticTooltip(output));
        }
    }

    @Override
    protected void draw(BitsRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        AllGuiTextures.JEI_ARROW.render(graphics, 100, 34);
        GuiGameElement.of(BitsBobs.MACHINES.get(machineId).block().get().asItem())
            .scale(1.5)
            .at(98, 8)
            .render(graphics);
        int ticks = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : 100;
        graphics.drawString(Minecraft.getInstance().font,
            Component.translatable("createevenmorerecipes.bitsbobs.jei_time", String.format("%.1f", ticks / 20f),
                String.format("%.1f", ticks / 40f)), 6, 64, 0x808080, false);
    }

    /** Info pages of the Bits & Bobs machines. */
    static void registerInfo(IRecipeRegistration registration) {
        BitsBobs.MACHINES.forEach((id, machine) -> registration.addItemStackInfo(machine.stack(),
            Component.translatable("createevenmorerecipes.info.bitsbobs." + id)));
    }
}
