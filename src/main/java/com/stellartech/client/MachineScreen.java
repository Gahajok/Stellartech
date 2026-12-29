package com.stellartech.client;

import com.stellartech.machine.MachineMenu;
import com.stellartech.machine.MachineType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(10, 16, 12, 54, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(
                    menu.energy() + " / " + menu.type().capacity + " FE"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF20242E);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC6CAD3);
        for (Slot slot : menu.slots) {
            graphics.fill(x + slot.x - 1, y + slot.y - 1, x + slot.x + 17, y + slot.y + 17, 0xFF3A3F4B);
            graphics.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, 0xFF8B909C);
        }
        // шкала энергии
        int height = (int) (52L * menu.energy() / menu.type().capacity);
        graphics.fill(x + 10, y + 16, x + 22, y + 70, 0xFF20242E);
        graphics.fill(x + 11, y + 69 - height, x + 21, y + 69, 0xFFE8453C);
        // прогресс переработки или горения топлива
        if (menu.type().kind != MachineType.Kind.OXYGEN) {
            graphics.fill(x + 78, y + 40, x + 108, y + 46, 0xFF3A3F4B);
            graphics.fill(x + 78, y + 40, x + 78 + (int) (30 * menu.progress()), y + 46, 0xFF35C46A);
        }
    }
}
