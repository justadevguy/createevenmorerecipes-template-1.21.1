package com.more_recipes.even_more_recipes.supply.contracts;

import java.util.List;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The crate of a courier contract: it knows where it was handed out and which contract it belongs to. */
public class SealedCrateItem extends Item {
    public record Crate(UUID instance, BlockPos from, ResourceLocation dimension) {
        static final Codec<Crate> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("instance").forGetter(Crate::instance),
            BlockPos.CODEC.fieldOf("from").forGetter(Crate::from),
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(Crate::dimension)
        ).apply(i, Crate::new));
    }

    public SealedCrateItem(Properties properties) {
        super(properties);
    }

    /** The player's position is a world position even next to a Sable structure. */
    static ItemStack of(ContractRef ref, Player player) {
        ItemStack stack = Contracts.CRATE.toStack();
        stack.set(Contracts.CRATE_DATA.get(), new Crate(ref.instance(), player.blockPosition(),
            player.level().dimension().location()));
        return stack;
    }

    static boolean delivers(ItemStack stack, ContractRef ref, Level level, BlockPos dock) {
        Crate crate = stack.get(Contracts.CRATE_DATA.get());
        double needed = ref.terms().courier();
        return crate != null && crate.instance().equals(ref.instance())
            && crate.dimension().equals(level.dimension().location())
            && SableCompat.distanceSqr(level, Vec3.atCenterOf(crate.from()), Vec3.atCenterOf(dock)) >= needed * needed;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Crate crate = stack.get(Contracts.CRATE_DATA.get());
        if (crate != null)
            tooltip.add(Component.translatable("createevenmorerecipes.contract.crate_from", crate.from().getX(),
                crate.from().getZ()).withStyle(ChatFormatting.GRAY));
    }
}
