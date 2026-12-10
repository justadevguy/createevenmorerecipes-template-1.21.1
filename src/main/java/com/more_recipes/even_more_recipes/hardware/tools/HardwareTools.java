package com.more_recipes.even_more_recipes.hardware.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.api.boiler.BoilerHeater;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Active hardware tools, spring boots, Blazesteel thermal hardware, brazing rods,
 * fastener maintenance packs, and offcut ballast blocks.
 */
public final class HardwareTools {

    public static final DeferredItem<HardwareSatchelItem> HARDWARE_SATCHEL =
        CreateEvenMoreRecipes.ITEMS.registerItem("hardware_satchel",
            HardwareSatchelItem::new, new Item.Properties().stacksTo(1));

    public static final DeferredItem<SpringBootsItem> IRON_SPRING_BOOTS =
        CreateEvenMoreRecipes.ITEMS.registerItem("iron_spring_boots",
            p -> new SpringBootsItem(ArmorMaterials.IRON, SpringBootsItem.Tier.IRON, p),
            new Item.Properties().durability(240));
    public static final DeferredItem<SpringBootsItem> STEEL_SPRING_BOOTS =
        CreateEvenMoreRecipes.ITEMS.registerItem("steel_spring_boots",
            p -> new SpringBootsItem(ArmorMaterials.IRON, SpringBootsItem.Tier.STEEL, p),
            new Item.Properties().durability(420));
    public static final DeferredItem<SpringBootsItem> TITANIUM_SPRING_BOOTS =
        CreateEvenMoreRecipes.ITEMS.registerItem("titanium_spring_boots",
            p -> new SpringBootsItem(ArmorMaterials.DIAMOND, SpringBootsItem.Tier.TITANIUM, p),
            new Item.Properties().durability(720));

    public static final DeferredItem<ThermalLanceItem> THERMAL_LANCE =
        CreateEvenMoreRecipes.ITEMS.registerItem("thermal_lance",
            ThermalLanceItem::new, new Item.Properties().durability(1200).fireResistant());

    public static final DeferredItem<Item> BRAZING_ROD =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("brazing_rod");
    public static final DeferredItem<Item> FASTENER_MAINTENANCE_PACK =
        CreateEvenMoreRecipes.ITEMS.registerSimpleItem("fastener_maintenance_pack");

    public static final DeferredBlock<BlazesteelImmersionRodBlock> BLAZESTEEL_IMMERSION_ROD =
        CreateEvenMoreRecipes.BLOCKS.registerBlock("blazesteel_immersion_rod", BlazesteelImmersionRodBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(5.5f, 8.0f)
                .sound(SoundType.METAL).noOcclusion().lightLevel(s -> 10).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> BLAZESTEEL_IMMERSION_ROD_ITEM =
        CreateEvenMoreRecipes.ITEMS.registerItem("blazesteel_immersion_rod",
            p -> new BlockItem(BLAZESTEEL_IMMERSION_ROD.get(), p.fireResistant()));

    public static final DeferredBlock<Block> IRON_BALLAST = regBallast("iron_ballast", 5.5f);
    public static final DeferredBlock<Block> CAST_IRON_BALLAST = regBallast("cast_iron_ballast", 6.5f);
    public static final DeferredBlock<Block> TITANIUM_BALLAST = regBallast("titanium_ballast", 8.0f);

    private HardwareTools() {}

    private static DeferredBlock<Block> regBallast(String id, float strength) {
        DeferredBlock<Block> b = CreateEvenMoreRecipes.BLOCKS.registerBlock(id, Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(strength, strength * 2.0f)
                .sound(SoundType.METAL).requiresCorrectToolForDrops());
        CreateEvenMoreRecipes.ITEMS.registerItem(id, p -> new BlockItem(b.get(), p));
        return b;
    }

    public static void init() {}

    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(HardwareTools::onLivingFall);
        NeoForge.EVENT_BUS.addListener(HardwareTools::onLivingJump);
        NeoForge.EVENT_BUS.addListener(HardwareTools::onBlockDrops);
    }

    public static void commonSetup() {
        BoilerHeater.REGISTRY.register(BLAZESTEEL_IMMERSION_ROD.get(), (level, pos, state) -> 1.0f);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        List<ItemStack> list = new ArrayList<>();
        list.add(new ItemStack(HARDWARE_SATCHEL.get()));
        list.add(new ItemStack(IRON_SPRING_BOOTS.get()));
        list.add(new ItemStack(STEEL_SPRING_BOOTS.get()));
        list.add(new ItemStack(TITANIUM_SPRING_BOOTS.get()));
        list.add(new ItemStack(THERMAL_LANCE.get()));
        list.add(new ItemStack(BLAZESTEEL_IMMERSION_ROD.get()));
        list.add(new ItemStack(BRAZING_ROD.get()));
        list.add(new ItemStack(FASTENER_MAINTENANCE_PACK.get()));
        list.add(new ItemStack(IRON_BALLAST.get()));
        list.add(new ItemStack(CAST_IRON_BALLAST.get()));
        list.add(new ItemStack(TITANIUM_BALLAST.get()));
        return list;
    }

    private static void onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        ItemStack boots = entity.getItemBySlot(EquipmentSlot.FEET);
        if (boots.getItem() instanceof SpringBootsItem springBoots && event.getDistance() > 3.0f) {
            float mult = 1.0f - springBoots.springTier().fallReduction;
            event.setDamageMultiplier(event.getDamageMultiplier() * mult);
            if (!entity.level().isClientSide) {
                entity.level().playSound(null, entity.blockPosition(), SoundEvents.PISTON_CONTRACT,
                    SoundSource.PLAYERS, 0.35f, 1.4f);
            }
        }
    }

    private static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.isSprinting()) {
            return;
        }
        ItemStack boots = entity.getItemBySlot(EquipmentSlot.FEET);
        if (boots.getItem() instanceof SpringBootsItem springBoots) {
            Vec3 v = entity.getDeltaMovement();
            entity.setDeltaMovement(v.x, v.y + springBoots.springTier().jumpBoost, v.z);
        }
    }

    private static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getTool().getItem() instanceof ThermalLanceItem)) {
            return;
        }
        for (ItemEntity dropEntity : event.getDrops()) {
            ItemStack stack = dropEntity.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            Optional<RecipeHolder<SmeltingRecipe>> recipe = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), level);
            if (recipe.isPresent()) {
                ItemStack smelted = recipe.get().value().assemble(new SingleRecipeInput(stack), level.registryAccess());
                if (!smelted.isEmpty()) {
                    smelted.setCount(smelted.getCount() * stack.getCount());
                    dropEntity.setItem(smelted);
                }
            }
        }
    }
}
