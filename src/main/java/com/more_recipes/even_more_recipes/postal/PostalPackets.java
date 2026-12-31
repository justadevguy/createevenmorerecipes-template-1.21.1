package com.more_recipes.even_more_recipes.postal;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.postal.stamp.AddressBookItem;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client to server: a sneak + scroll over a held Address Book selects the next / previous address. */
public final class PostalPackets {

    private PostalPackets() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(CycleBook.TYPE, CycleBook.CODEC, PostalPackets::handle);
    }

    public record CycleBook(int delta) implements CustomPacketPayload {
        public static final Type<CycleBook> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "postal_cycle_book"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CycleBook> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CycleBook::delta, CycleBook::new);

        @Override
        public Type<CycleBook> type() {
            return TYPE;
        }
    }

    private static void handle(CycleBook packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            int delta = Integer.signum(packet.delta());
            if (delta == 0)
                return;
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = player.getItemInHand(hand);
                if (stack.getItem() instanceof AddressBookItem) {
                    AddressBookItem.cycle(player, stack, delta);
                    return;
                }
            }
        });
    }
}
