package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;

import net.minecraft.world.item.ItemStack;

/**
 * Tracking: a packager's finished box gets its tracking number as it is put on the tray or into the exit queue, and the
 * queue is kept in priority order. {@code attemptToSend} has exactly one of each (verified with javap).
 */
@Mixin(PackagerBlockEntity.class)
public abstract class PackagerBlockEntityTrackingMixin {

    @WrapOperation(method = "attemptToSend", at = @At(value = "INVOKE",
        target = "Ljava/util/List;add(Ljava/lang/Object;)Z"), remap = false)
    private boolean createevenmorerecipes$queueTracked(List<Object> queue, Object entry, Operation<Boolean> original) {
        PackagerBlockEntity self = (PackagerBlockEntity) (Object) this;
        BigItemStack box = (BigItemStack) entry;
        Tracking.packed(self.getLevel(), self.getBlockPos(), box.stack);
        @SuppressWarnings({"unchecked", "rawtypes"})
        List<BigItemStack> boxes = (List) queue;
        Tracking.enqueue(boxes, box);
        return true;
    }

    @WrapOperation(method = "attemptToSend", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
        target = "Lcom/simibubi/create/content/logistics/packager/PackagerBlockEntity;heldBox:Lnet/minecraft/world/item/ItemStack;"),
        remap = false)
    private void createevenmorerecipes$trayTracked(PackagerBlockEntity self, ItemStack box, Operation<Void> original) {
        Tracking.packed(self.getLevel(), self.getBlockPos(), box);
        original.call(self, box);
    }
}
