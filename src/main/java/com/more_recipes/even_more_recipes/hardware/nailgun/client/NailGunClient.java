package com.more_recipes.even_more_recipes.hardware.nailgun.client;

import com.more_recipes.even_more_recipes.hardware.nailgun.NailGunItem;
import com.more_recipes.even_more_recipes.hardware.nailgun.NailGuns;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client side of the Nail Guns: outlines the glue box the held gun would place (or the glue it would remove). */
public final class NailGunClient {

    private static final Object SLOT = new Object();
    private static final int GREEN = 0x9FE8A0;
    private static final int RED = 0xE87070;

    private NailGunClient() {}

    public static void init(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(NailGunClient::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        NailGunItem gun = null;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack s = player.getItemInHand(hand);
            if (s.getItem() instanceof NailGunItem g) {
                gun = g;
                break;
            }
        }
        if (gun == null) {
            return;
        }
        BlockHitResult hit;
        if (gun.type.reach > 0) {
            hit = NailGunItem.reachTarget(player, gun.type.reach);
        } else {
            hit = mc.hitResult instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK ? b : null;
        }
        if (hit == null) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        // Blocks on a Sable sub-level live in plot space: skip the world-space outline there.
        if (SableCompanion.INSTANCE.getContainingClient(pos) != null) {
            return;
        }
        AABB box;
        int color;
        if (player.isShiftKeyDown()) {
            box = null;
            for (var e : mc.level.getEntitiesOfClass(com.simibubi.create.content.contraptions.glue.SuperGlueEntity.class,
                new AABB(pos).inflate(0.1))) {
                if (e.contains(pos)) {
                    box = box == null ? e.getBoundingBox() : box.minmax(e.getBoundingBox());
                }
            }
            color = RED;
        } else {
            box = NailGuns.glueBox(gun.type, pos, hit.getDirection());
            color = NailGuns.countSolid(mc.level, box) >= 2 && !NailGuns.covered(mc.level, box) ? GREEN : RED;
        }
        if (box != null) {
            Outliner.getInstance().showAABB(SLOT, box).colored(color).lineWidth(1 / 32f);
        }
    }
}
