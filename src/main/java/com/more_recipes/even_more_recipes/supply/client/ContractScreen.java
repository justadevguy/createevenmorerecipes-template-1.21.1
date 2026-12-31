package com.more_recipes.even_more_recipes.supply.client;

import com.more_recipes.even_more_recipes.supply.contracts.ContractPackets;
import com.more_recipes.even_more_recipes.supply.contracts.ContractRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** The Freight Office: three tabs (offers, taken contracts, exchange), one entry per row, mouse wheel to scroll. */
public class ContractScreen extends Screen {

    private static final int WIDTH = 280;
    private static final int HEIGHT = 210;
    private static final int TOP_PAD = 44;
    private static final int ROW = 38;
    private static final int VISIBLE = 4;

    private static int tab;

    private CompoundTag data;
    private int scroll;

    private ContractScreen(CompoundTag data) {
        super(Component.translatable("block.createevenmorerecipes.freight_office"));
        this.data = data;
    }

    public static void open(CompoundTag data) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ContractScreen screen) {
            screen.data = data;
            screen.rebuildWidgets();
        } else
            minecraft.setScreen(new ContractScreen(data));
    }

    private int left() {
        return (width - WIDTH) / 2;
    }

    private int top() {
        return (height - HEIGHT) / 2;
    }

    private void press(int action, String id) {
        PacketDistributor.sendToServer(new ContractPackets.Press(BlockPos.of(data.getLong("Pos")), action, id));
    }

    private ListTag entries() {
        return data.getList(tab == 0 ? "Offers" : tab == 1 ? "Active" : "Exchange", Tag.TAG_COMPOUND);
    }

    private ContractRef ref(int index) {
        var ops = minecraft.level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return ContractRef.CODEC.parse(ops, entries().getCompound(index)).result().orElse(null);
    }

    @Override
    protected void init() {
        String[] tabs = {"offers", "active", "exchange"};
        for (int i = 0; i < tabs.length; i++) {
            int index = i;
            Button button = Button.builder(Component.translatable("createevenmorerecipes.contract.tab." + tabs[i]),
                b -> {
                    tab = index;
                    scroll = 0;
                    rebuildWidgets();
                }).bounds(left() + 6 + i * 74, top() + 20, 70, 16).build();
            button.active = tab != i;
            addRenderableWidget(button);
        }
        scroll = Math.max(0, Math.min(scroll, entries().size() - VISIBLE));
        for (int i = scroll; i < Math.min(entries().size(), scroll + VISIBLE); i++) {
            int y = top() + TOP_PAD + (i - scroll) * ROW + 8;
            String action;
            String id;
            int press;
            boolean enabled = true;
            if (tab == 2) {
                CompoundTag row = entries().getCompound(i);
                action = "buy";
                press = ContractPackets.BUY;
                id = row.getString("Id");
                enabled = row.getInt("Level") <= data.getInt("Level")
                    && row.getInt("Cost") <= data.getInt("Vouchers");
            } else {
                ContractRef ref = ref(i);
                if (ref == null)
                    continue;
                action = tab == 0 ? "take" : "drop";
                press = tab == 0 ? ContractPackets.TAKE : ContractPackets.DROP;
                id = tab == 0 ? ref.contract().toString() : ref.instance().toString();
                enabled = tab == 1 || data.getList("Active", Tag.TAG_COMPOUND).size() < data.getInt("Max");
            }
            String target = id;
            int code = press;
            Button button = Button.builder(Component.translatable("createevenmorerecipes.contract." + action),
                b -> press(code, target)).bounds(left() + WIDTH - 54, y, 46, 18).build();
            button.active = enabled;
            addRenderableWidget(button);
        }
        if (tab == 0) {
            Button reroll = Button.builder(Component.translatable("createevenmorerecipes.contract.reroll",
                ContractPackets.REROLL_COST), b -> press(ContractPackets.REROLL, ""))
                .bounds(left() + WIDTH - 96, top() + HEIGHT - 20, 88, 16).build();
            reroll.active = data.getInt("Vouchers") >= ContractPackets.REROLL_COST;
            addRenderableWidget(reroll);
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.fill(left(), top(), left() + WIDTH, top() + HEIGHT, 0xF0282218);
        graphics.renderOutline(left(), top(), WIDTH, HEIGHT, 0xFFC8A050);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = left();
        int y = top();
        int level = data.getInt("Level");
        int next = data.getInt("Next");
        graphics.drawString(font, Component.translatable("createevenmorerecipes.contract.header",
            Component.translatable("createevenmorerecipes.contract.level." + level),
            next < 0 ? data.getInt("Reputation") : data.getInt("Reputation") + "/" + next,
            data.getInt("Vouchers")), x + 8, y + 7, 0xFFE0A0);
        ListTag entries = entries();
        if (entries.isEmpty())
            graphics.drawString(font, Component.translatable("createevenmorerecipes.contract.empty." + tab),
                x + 8, y + TOP_PAD + 8, 0xA09880);
        List<Component> hover = new ArrayList<>();
        for (int i = scroll; i < Math.min(entries.size(), scroll + VISIBLE); i++) {
            int rowY = y + TOP_PAD + (i - scroll) * ROW;
            if (tab == 2) {
                CompoundTag row = entries.getCompound(i);
                ItemStack item = ItemStack.parseOptional(minecraft.level.registryAccess(), row.getCompound("Item"));
                graphics.renderItem(item, x + 8, rowY + 8);
                graphics.renderItemDecorations(font, item, x + 8, rowY + 8);
                graphics.drawString(font, item.getHoverName(), x + 30, rowY + 6, 0xFFFFFF);
                Component price = row.getInt("Level") > level
                    ? Component.translatable("createevenmorerecipes.contract.needs_level",
                        Component.translatable("createevenmorerecipes.contract.level." + row.getInt("Level")))
                    : Component.translatable("createevenmorerecipes.contract.price", row.getInt("Cost"));
                graphics.drawString(font, price, x + 30, rowY + 18, 0xA0D0E0);
                continue;
            }
            ContractRef ref = ref(i);
            if (ref == null)
                continue;
            graphics.drawString(font, ref.title().copy().append(ref.terms().tag()).append(tab == 1 ? "  " + ref.percent() + "%" : ""),
                x + 8, rowY + 3, 0xFFFFFF);
            int iconX = x + 8;
            for (ContractRef.Line line : ref.lines()) {
                graphics.renderItem(line.icon(), iconX, rowY + 14);
                if (mouseX >= iconX && mouseX < iconX + 16 && mouseY >= rowY + 14 && mouseY < rowY + 30)
                    hover.add(line.text());
                iconX += 20;
            }
            graphics.drawString(font, Component.translatable("createevenmorerecipes.contract.reward",
                ref.vouchers(), ref.reputation()), Math.max(iconX + 4, x + 96), rowY + 19, 0xA0D0E0);
        }
        if (tab == 0)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.contract.new_in",
                data.getInt("Refresh") / 60 + 1), x + 8, y + HEIGHT - 16, 0xA09880);
        if (tab == 1)
            graphics.drawString(font, Component.translatable("createevenmorerecipes.contract.slots",
                entries.size(), data.getInt("Max")), x + 8, y + HEIGHT - 16, 0xA09880);
        if (!hover.isEmpty())
            graphics.renderComponentTooltip(font, hover, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int next = Math.max(0, Math.min(entries().size() - VISIBLE, scroll - (int) Math.signum(scrollY)));
        if (next != scroll) {
            scroll = next;
            rebuildWidgets();
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
