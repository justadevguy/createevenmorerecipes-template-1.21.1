package com.more_recipes.even_more_recipes.awayfactory.client;

import com.more_recipes.even_more_recipes.awayfactory.FactoryDockBlockEntity;
import com.more_recipes.even_more_recipes.awayfactory.FactoryLedgerBlockEntity;
import com.more_recipes.even_more_recipes.awayfactory.SurveyToolItem;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Outlines the picked Ledger, its area and its docks while the Factory Survey Tool is in the hand. */
public final class SurveyToolClient {

    private static final int AREA = 0xE8B04A;
    private static final int CORNER = 0x7FD7FF;
    private static final int INPUT = 0x6FCF6F;
    private static final int OUTPUT = 0xF08A4B;

    public static void init() {
        NeoForge.EVENT_BUS.addListener(SurveyToolClient::onClientTick);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null)
            return;
        ItemStack tool = mc.player.getMainHandItem();
        if (!(tool.getItem() instanceof SurveyToolItem))
            return;
        BlockPos pos = SurveyToolItem.ledger(tool, mc.level);
        if (pos == null || !(mc.level.getBlockEntity(pos) instanceof FactoryLedgerBlockEntity ledger))
            return;
        show("ledger", new AABB(pos), AREA);
        if (ledger.area() != null)
            show("area", AABB.of(ledger.area()), AREA);
        for (BlockPos dock : ledger.docks())
            if (mc.level.getBlockEntity(dock) instanceof FactoryDockBlockEntity be)
                show("dock_" + dock.asLong(), new AABB(dock), be.isInput() ? INPUT : OUTPUT);
        BlockPos corner = SurveyToolItem.corner(tool);
        if (corner != null) {
            BlockPos other = mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                ? hit.getBlockPos() : corner;
            show("corner", AABB.of(BoundingBox.fromCorners(corner, other)), CORNER);
        }
    }

    private static void show(String slot, AABB box, int colour) {
        Outliner.getInstance().showAABB("cemr_survey_" + slot, box).colored(colour).lineWidth(1 / 16f);
    }

    private SurveyToolClient() {}
}
