package com.more_recipes.even_more_recipes.weaponkit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registers the weapons and tools of tools/tables/weapons_table.py (GeneratedWeapons). */
public final class WeaponKit {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, CreateEvenMoreRecipes.MODID);
    private static final List<DeferredHolder<Item, Item>> ALL = new ArrayList<>();

    static {
        for (WeaponSpec spec : GeneratedWeapons.SETS) {
            Tier tier = tier(spec);
            for (String piece : spec.pieces()) {
                String[] p = piece.split(":"); // "glaive:sword": a shape of the table that fights like a sword
                ALL.add(ITEMS.register(spec.set() + "_" + p[0], () -> make(spec, tier, p[p.length - 1])));
            }
        }
    }

    private WeaponKit() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    public static List<Item> tabItems() {
        return ALL.stream().map(DeferredHolder::get).toList();
    }

    private static Tier tier(WeaponSpec spec) {
        TagKey<Block> cannot = switch (spec.mines()) {
            case "iron" -> BlockTags.INCORRECT_FOR_IRON_TOOL;
            case "netherite" -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
            default -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
        };
        Supplier<Ingredient> repair = () -> spec.material().startsWith("#")
            ? Ingredient.of(ItemTags.create(ResourceLocation.parse(spec.material().substring(1))))
            : Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(spec.material())));
        return new SimpleTier(cannot, spec.durability(), spec.speed(), spec.bonus(), spec.enchant(), repair);
    }

    private static Item make(WeaponSpec spec, Tier tier, String piece) {
        Item.Properties props = new Item.Properties();
        if (spec.fireproof())
            props.fireResistant();
        return switch (piece) {
            case "sword" -> sword(spec, tier, props.attributes(SwordItem.createAttributes(tier, 3, -2.4F)));
            case "cleaver" -> sword(spec, tier, props.attributes(SwordItem.createAttributes(tier, 5, -3.0F)));
            case "flail" -> sword(spec, tier, props.attributes(SwordItem.createAttributes(tier, 6, -3.2F)));
            case "scythe" -> sword(spec, tier, props.attributes(SwordItem.createAttributes(tier, 4, -2.7F)));
            case "dagger" -> sword(spec, tier, props.attributes(SwordItem.createAttributes(tier, 1, -1.6F)));
            case "pickaxe" -> new PickaxeItem(tier, props.attributes(PickaxeItem.createAttributes(tier, 1.0F, -2.8F))) {
                @Override
                public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
                    hit(spec, target, attacker);
                    return super.hurtEnemy(stack, target, attacker);
                }
            };
            case "axe" -> new AxeItem(tier, props.attributes(AxeItem.createAttributes(tier, 5.0F, -3.0F))) {
                @Override
                public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
                    hit(spec, target, attacker);
                    return super.hurtEnemy(stack, target, attacker);
                }
            };
            case "shovel" -> new ShovelItem(tier, props.attributes(ShovelItem.createAttributes(tier, 1.5F, -3.0F)));
            case "hammer" -> sword(spec, tier, props.attributes(SwordItem.createAttributes(tier, 7, -3.3F)));
            case "shield" -> new ShieldItem(props.durability(spec.durability())) {
                @Override
                public boolean isValidRepairItem(ItemStack stack, ItemStack repairing) {
                    return tier.getRepairIngredient().test(repairing);
                }
            };
            case "hoe" -> new HoeItem(tier, props.attributes(HoeItem.createAttributes(tier, -spec.bonus(), 0.0F)));
            default -> throw new IllegalArgumentException(piece);
        };
    }

    private static Item sword(WeaponSpec spec, Tier tier, Item.Properties props) {
        return new SwordItem(tier, props) {
            @Override
            public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
                hit(spec, target, attacker);
                return super.hurtEnemy(stack, target, attacker);
            }
        };
    }

    private static void hit(WeaponSpec spec, LivingEntity target, LivingEntity attacker) {
        if (target.level().isClientSide)
            return;
        for (WeaponSpec.Hit hit : spec.hits()) {
            switch (hit.kind()) {
                case "effect" -> target.addEffect(new MobEffectInstance( // effect, seconds, level
                    BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(hit.s(0))).orElseThrow(),
                    hit.i(1) * 20, hit.i(2)), attacker);
                case "knockback" -> target.knockback(hit.d(0), attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
                case "fire" -> target.igniteForSeconds(hit.i(0));
                case "chill" -> { // seconds fully frozen (frost thaws by 2 a tick)
                    if (target.canFreeze())
                        target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + hit.i(0) * 40));
                }
                case "lifesteal" -> attacker.heal((float) hit.d(0));
                case "bonus" -> { // "#entity tag", extra damage
                    if (target.getType().is(TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(hit.s(0).substring(1))))) {
                        target.invulnerableTime = 0;
                        target.hurt(target.damageSources().magic(), (float) hit.d(1));
                    }
                }
                default -> throw new IllegalArgumentException(hit.kind());
            }
        }
    }
}
