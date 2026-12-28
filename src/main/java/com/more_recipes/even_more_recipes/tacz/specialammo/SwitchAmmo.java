package com.more_recipes.even_more_recipes.tacz.specialammo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The switch-ammo key: picks the next kind of the held gun's caliber and empties the magazine so a reload loads it. */
public record SwitchAmmo() implements CustomPacketPayload {

    public static final SwitchAmmo INSTANCE = new SwitchAmmo();
    public static final Type<SwitchAmmo> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "switch_ammo"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SwitchAmmo> CODEC = StreamCodec.unit(INSTANCE);

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (packet, context) -> context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player)
                run(player);
        }));
    }

    @Override
    public Type<SwitchAmmo> type() {
        return TYPE;
    }

    public static Component name(ResourceLocation ammo) {
        return AmmoItemBuilder.create().setId(ammo).build().getHoverName();
    }

    private static void run(ServerPlayer player) {
        ItemStack gun = player.getMainHandItem();
        IGun iGun = IGun.getIGunOrNull(gun);
        if (iGun == null || !(gun.getItem() instanceof AbstractGunItem item)
            || IGunOperator.fromLivingEntity(player).getSynReloadState().getStateType().isReloading())
            return;
        ResourceLocation own = SpecialAmmo.gunAmmo(gun);
        if (own == null)
            return;
        List<ResourceLocation> kinds = new ArrayList<>();
        if (player.isCreative()) {
            kinds.add(own);
            TimelessAPI.getAllCommonAmmoIndex().stream().map(Map.Entry::getKey)
                .filter(id -> !id.equals(own) && SpecialAmmo.sameCaliber(gun, id)).forEach(kinds::add);
        } else {
            IItemHandler inventory = player.getCapability(Capabilities.ItemHandler.ENTITY);
            if (inventory == null)
                return;
            kinds.addAll(SpecialAmmo.carried(inventory, gun));
            if (!kinds.contains(SpecialAmmo.loaded(gun)))
                kinds.add(SpecialAmmo.loaded(gun));
        }
        kinds.sort(Comparator.comparing(ResourceLocation::toString));
        ResourceLocation current = SpecialAmmo.selected(gun);
        if (current == null || !kinds.contains(current))
            current = SpecialAmmo.loaded(gun);
        ResourceLocation next = kinds.get((kinds.indexOf(current) + 1) % kinds.size());
        if (next.equals(current)) {
            player.displayClientMessage(Component.translatable(CreateEvenMoreRecipes.MODID + ".ammo.none"), true);
            return;
        }
        SpecialAmmo.select(gun, next);
        if (!next.equals(SpecialAmmo.loaded(gun))) {
            if (player.isCreative()) {
                SpecialAmmo.setLoaded(gun, next);
            } else {
                item.unloadAmmo(gun, player, true, -1);
                // Rounds TaCZ cannot give back stay in: they keep their kind.
                if (iGun.getCurrentAmmoCount(gun) == 0 && !iGun.hasBulletInBarrel(gun))
                    SpecialAmmo.setLoaded(gun, next);
            }
        }
        player.displayClientMessage(Component.translatable(CreateEvenMoreRecipes.MODID + ".ammo.switched", name(next)), true);
    }
}
