package com.more_recipes.even_more_recipes.attachkit;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExt;
import com.more_recipes.even_more_recipes.logext.LogExtKind;
import com.more_recipes.even_more_recipes.util.BlockKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import net.minecraft.world.level.material.MapColor;

/** Plates that attach to a host block, one line each: tools/tables/attachments_table.py writes {@link GeneratedAttachments}. */
public final class AttachmentKit {

    private AttachmentKit() {}

    public static void attachment(String id, LogExtKind host, MapColor colour, AttachmentAction... actions) {
        List<AttachmentAction> does = List.of(actions);
        boolean signals = does.stream().anyMatch(a -> a.kind() == AttachmentAction.Kind.SIGNAL || a.kind() == AttachmentAction.Kind.LOW);
        List<BlockKit<AttachmentBlock, AttachmentBlockEntity>> self = new ArrayList<>(1);
        self.add(BlockKit.block(id, props -> new AttachmentBlock(props, host, signals, () -> self.get(0).type()),
            WorkshopMachines.properties(colour).strength(1.5f, 6f))
            .<AttachmentBlockEntity>entity((type, pos, state) -> new AttachmentBlockEntity(type, pos, state, host, does)).tab()
            .display(LogExt.DISPLAY_SOURCE));
    }

    public static void init() {
        GeneratedAttachments.init();
    }
}
