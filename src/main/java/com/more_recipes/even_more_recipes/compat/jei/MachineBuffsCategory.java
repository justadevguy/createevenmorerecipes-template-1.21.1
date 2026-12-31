package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrication;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffReturns;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "Machine Buffs" page (replaced Lubrication's "Lubricants" page in the Maintenance update): one entry per
 * Lubrication grade ({@link Lubricant}: machine speed, Trip Hammer speed, how long it lasts) and per Maintenance buff
 * grade ({@link BuffGrade}: channel and effect, how long it lasts, cap bonus / cooldown / generator capacity / cutting
 * bonus). Internal grades (Overdrive cooldown, Governor) are left out. Not a real recipe type: the records only carry
 * data to JEI. Catalysts are looked up by id, so a missing one is skipped. Title {@code createevenmorerecipes.recipe.machine_buffs}.
 */
@ParametersAreNonnullByDefault
public class MachineBuffsCategory extends CreateRecipeCategory<MachineBuffsCategory.BuffRecipe> {

    /** Item ids of the blocks and tools that give buffs, looked up at runtime. */
    static final List<String> CATALYST_IDS = List.of("drip_oiler", "compressed_drip_oiler", "central_lubricator",
        "oil_can", "steel_oil_can", "coolant_jacket", "compressed_coolant_jacket", "cutting_fluid_nozzle",
        "compressed_cutting_fluid_nozzle", "oxygen_lance", "compressed_oxygen_lance", "overdrive_coil", "service_bay", "compressed_service_bay", "maintenance_kit",
        "service_gauge", "maintenance_tablet", "supercompressed_drip_oiler", "supercompressed_coolant_jacket",
        "supercompressed_cutting_fluid_nozzle", "supercompressed_oxygen_lance", "supercompressed_service_bay",
        "booster_injector", "compressed_booster_injector", "afterburner", "booster_cell", "booster_bay");

    private static final String KEY = "createevenmorerecipes.maintenance.jei.";

    public MachineBuffsCategory(Info<BuffRecipe> info) {
        super(info);
    }

    public static CreateRecipeCategory<BuffRecipe> create() {
        return new CreateRecipeCategory.Builder<BuffRecipe>(BuffRecipe.class)
            .addRecipes(MachineBuffsCategory::load)
            .itemIcon(LubricationJEI.optional("maintenance_kit").orElse(Lubrication.GREASE.get()))
            .emptyBackground(178, 70)
            .build(LubricationJEI.id("machine_buffs"), MachineBuffsCategory::new);
    }

    /** One entry: exactly one of the two is set. */
    public record BuffRecipe(@Nullable Lubricant lubricant, @Nullable BuffGrade grade) implements Recipe<RecipeInput> {
        @Override public boolean matches(RecipeInput input, Level level) { return false; }
        @Override public ItemStack assemble(RecipeInput input, HolderLookup.Provider registries) { return ItemStack.EMPTY; }
        @Override public boolean canCraftInDimensions(int width, int height) { return false; }
        @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return ItemStack.EMPTY; }
        @Override public RecipeSerializer<?> getSerializer() { return RecipeSerializer.SHAPELESS_RECIPE; }
        @Override public RecipeType<?> getType() { return RecipeType.CRAFTING; }
    }

    private static Collection<RecipeHolder<BuffRecipe>> load() {
        List<RecipeHolder<BuffRecipe>> out = new ArrayList<>();
        for (Lubricant lubricant : Lubricant.ALL)
            out.add(new RecipeHolder<>(LubricationJEI.id("machine_buffs/" + lubricant.id()), new BuffRecipe(lubricant, null)));
        for (BuffChannel channel : BuffChannel.VALUES)
            for (BuffGrade grade : BuffGrades.all())
                if (grade.channel() == channel && channel != BuffChannel.COOLDOWN && channel != BuffChannel.GOVERNOR)
                    out.add(new RecipeHolder<>(LubricationJEI.id("machine_buffs/" + grade.id()), new BuffRecipe(null, grade)));
        return out;
    }

    private static List<Fluid> sources(BuffGrade grade) {
        List<Fluid> fluids = new ArrayList<>();
        for (Fluid fluid : BuffGrades.fluidsOf(grade))
            if (fluid.defaultFluidState().isSource())
                fluids.add(fluid);
        return fluids;
    }

    @Override
    @SuppressWarnings("removal") // setFluidRenderer, as in Create's own addFluidSlot
    protected void setRecipe(IRecipeLayoutBuilder builder, BuffRecipe recipe, IFocusGroup focuses) {
        var slot = builder.addSlot(RecipeIngredientRole.INPUT, 4, 4).setBackground(getRenderedSlot(), -1, -1);
        if (recipe.lubricant() != null) {
            Lubricant lubricant = recipe.lubricant();
            if (lubricant.isFluid()) {
                FluidStack stack = new FluidStack(lubricant.fluid().get(), 1000);
                slot.addIngredient(NeoForgeTypes.FLUID_STACK, stack).setFluidRenderer(stack.getAmount(), false, 16, 16);
            } else {
                slot.addItemStack(new ItemStack(lubricant.item().get()));
            }
            return;
        }
        BuffGrade grade = recipe.grade();
        if (grade.isFluid()) {
            for (Fluid fluid : sources(grade))
                slot.addIngredient(NeoForgeTypes.FLUID_STACK, new FluidStack(fluid, 1000)).setFluidRenderer(1000, false, 16, 16);
        } else {
            LubricationJEI.optional(grade.id()).ifPresent(item -> slot.addItemStack(new ItemStack(item)));
        }
    }

    @Override
    protected void draw(BuffRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        if (recipe.lubricant() != null) {
            Lubricant lubricant = recipe.lubricant();
            graphics.drawString(font, lubricant.displayName(), 26, 8, 0x404040, false);
            graphics.drawString(font, Component.translatable("createevenmorerecipes.lubricants.speed",
                Lubrications.formatFactor(lubricant.speed())), 4, 26, 0x404040, false);
            graphics.drawString(font, Component.translatable("createevenmorerecipes.lubricants.hammer",
                Lubrications.formatFactor(lubricant.hammerSpeed())), 4, 36, 0x404040, false);
            Component last = lubricant.isFluid()
                ? Component.translatable("createevenmorerecipes.lubricants.fluid_rate", Lubrications.formatFactor(lubricant.ticksPerMb() / 20f))
                : Component.translatable("createevenmorerecipes.lubricants.grease_time", Lubrications.formatFactor(lubricant.greaseTicks() / 1200f));
            graphics.drawString(font, last, 4, 46, 0x808080, false);
            return;
        }
        BuffGrade grade = recipe.grade();
        graphics.drawString(font, grade.displayName(), 26, 4, 0x404040, false);
        graphics.drawString(font, Component.translatable(grade.channel().langKey()).withStyle(grade.channel().color()),
            26, 14, 0xFFFFFF, true);
        graphics.drawString(font, MachineBuffs.effect(null, grade), 4, 26, 0x404040, false);
        Component last = BuffGrades.isBurst(grade)
            ? Component.translatable(KEY + "burst", BuffGrades.burstCost(grade), MachineBuffs.time(grade.ticks()))
            : grade.isFluid()
            ? Component.translatable("createevenmorerecipes.lubricants.fluid_rate", Lubrications.formatFactor(grade.ticksPerMb() / 20f))
            : Component.translatable(KEY + "lasts", MachineBuffs.time(grade.ticks()));
        graphics.drawString(font, last, 4, 36, 0x808080, false);
        Component extra = switch (grade.channel()) {
            case OVERDRIVE -> Component.translatable("createevenmorerecipes.maintenance.overdrive_tooltip",
                MachineBuffs.time(BuffGrades.OVERDRIVE_COOLDOWN));
            case DAMPING -> Component.translatable(KEY + "generator", Lubrications.formatFactor(2 - grade.value()));
            case CUTTING -> Component.translatable(KEY + "cutting", Lubrications.formatFactor(MachineBuffs.CUTTING_SPEED));
            case ASSIST -> Component.translatable(KEY + "assist");
            case CATALYSIS -> Component.translatable(KEY + "catalysis");
            case FERTILE -> grade == BuffGrades.LIQUID_EXPERIENCE ? Component.translatable(KEY + "animals")
                : grade == BuffGrades.LIQUID_LIGHT ? Component.translatable(KEY + "crops") : null;
            default -> grade.capBonus() > 0 ? Component.translatable("createevenmorerecipes.maintenance.cap_tooltip",
                Lubrications.formatFactor(grade.capBonus())) : null;
        };
        if (extra != null)
            graphics.drawString(font, extra.copy().withStyle(ChatFormatting.DARK_GRAY), 4, 46, 0x808080, false);
        BuffReturns.Return ret = BuffReturns.of(grade);
        if (ret != null)
            graphics.drawString(font, Component.translatable(KEY + "returns", new FluidStack(ret.fluid().get(), 1).getHoverName(),
                Lubrications.formatFactor(ret.ratio())).withStyle(ChatFormatting.DARK_GRAY), 4, 56, 0x808080, false);
    }

    /** Every block and tool that gives buffs, every grease and buff item, as catalysts; missing ones are skipped. */
    @Override
    public void registerCatalysts(IRecipeCatalystRegistration registration) {
        for (String id : CATALYST_IDS)
            LubricationJEI.optional(id).ifPresent(item -> registration.addRecipeCatalyst(new ItemStack(item), getRecipeType()));
    }
}
