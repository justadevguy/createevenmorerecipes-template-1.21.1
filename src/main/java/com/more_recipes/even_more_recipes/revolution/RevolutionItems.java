package com.more_recipes.even_more_recipes.revolution;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Mechanisms, grinding media, and machining blueprints for the Industrial Revolution update.
 */
public final class RevolutionItems {

    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateEvenMoreRecipes.MODID);

    /** Pattern ID stored on a {@link #MACHINING_BLUEPRINT} for CNC Milling and Welding recipes. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> BLUEPRINT_PATTERN =
        COMPONENTS.registerComponentType("blueprint_pattern", b -> b
            .persistent(ResourceLocation.CODEC)
            .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public static final DeferredItem<Item> CASTING_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("casting_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_CASTING_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_casting_mechanism", SequencedAssemblyItem::new);

    public static final DeferredItem<Item> INDUSTRIAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("industrial_mechanism");
    public static final DeferredItem<SequencedAssemblyItem> INCOMPLETE_INDUSTRIAL_MECHANISM =
        CreateEvenMoreRecipes.ITEMS.registerItem("incomplete_industrial_mechanism", SequencedAssemblyItem::new);

    public static final DeferredItem<Item> CAST_IRON_BALLS =
        CreateEvenMoreRecipes.ITEMS.registerItem("cast_iron_balls",
            p -> new Item(p.stacksTo(1).durability(512)));
    public static final DeferredItem<Item> STEEL_BALLS =
        CreateEvenMoreRecipes.ITEMS.registerItem("steel_balls",
            p -> new Item(p.stacksTo(1).durability(1024)));

    public static final DeferredItem<MachiningBlueprintItem> MACHINING_BLUEPRINT =
        CreateEvenMoreRecipes.ITEMS.registerItem("machining_blueprint",
            p -> new MachiningBlueprintItem(p.stacksTo(16)));

    private RevolutionItems() {}

    static void init() {}

    static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
    }

    static List<ItemStack> tabItems() {
        return List.of(
            CASTING_MECHANISM.toStack(),
            INDUSTRIAL_MECHANISM.toStack(),
            CAST_IRON_BALLS.toStack(),
            STEEL_BALLS.toStack(),
            MACHINING_BLUEPRINT.toStack()
        );
    }

    public static ResourceLocation getPattern(ItemStack stack) {
        return stack.get(BLUEPRINT_PATTERN.get());
    }

    public static void setPattern(ItemStack stack, ResourceLocation pattern) {
        if (pattern == null) {
            stack.remove(BLUEPRINT_PATTERN.get());
        } else {
            stack.set(BLUEPRINT_PATTERN.get(), pattern);
        }
    }

    public static class MachiningBlueprintItem extends Item {
        public MachiningBlueprintItem(Properties properties) {
            super(properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            ResourceLocation pattern = getPattern(stack);
            if (pattern != null) {
                tooltip.add(Component.translatable("item.createevenmorerecipes.machining_blueprint.pattern",
                    pattern.getPath()).withStyle(ChatFormatting.AQUA));
            } else {
                tooltip.add(Component.translatable("item.createevenmorerecipes.machining_blueprint.blank")
                    .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
