package com.more_recipes.even_more_recipes.tacz.specialammo;

import com.mojang.blaze3d.platform.InputConstants;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.tacz.guns.api.item.IGun;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The switch-ammo key and the loaded round in a gun's tooltip. */
@EventBusSubscriber(modid = CreateEvenMoreRecipes.MODID, value = Dist.CLIENT)
public final class SwitchAmmoClient {

    private static final KeyMapping KEY = new KeyMapping("key." + CreateEvenMoreRecipes.MODID + ".switch_ammo",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories." + CreateEvenMoreRecipes.MODID);

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(KEY);
    }

    @SubscribeEvent
    static void onTick(ClientTickEvent.Post event) {
        while (KEY.consumeClick())
            if (Minecraft.getInstance().player != null && IGun.getIGunOrNull(Minecraft.getInstance().player.getMainHandItem()) != null)
                PacketDistributor.sendToServer(SwitchAmmo.INSTANCE);
    }

    @SubscribeEvent
    static void onTooltip(ItemTooltipEvent event) {
        ItemStack gun = event.getItemStack();
        if (IGun.getIGunOrNull(gun) == null)
            return;
        ResourceLocation loaded = SpecialAmmo.loaded(gun);
        if (!loaded.equals(SpecialAmmo.gunAmmo(gun)))
            event.getToolTip().add(Component.translatable(CreateEvenMoreRecipes.MODID + ".ammo.loaded", SwitchAmmo.name(loaded))
                .withStyle(ChatFormatting.GOLD));
    }

    private SwitchAmmoClient() {}
}
