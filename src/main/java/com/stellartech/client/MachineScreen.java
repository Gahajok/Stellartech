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
    protected void init() {
        super.init();
        this.titleLabelX = 30;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isHovering(10, 15, 14, 56, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.literal(
                    menu.energy() + " / " + menu.type().capacity + " FE"), mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFF2F4F8, true);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB0B8C8, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // Внешняя чёрная обводка и объёмный металлический корпус
        graphics.fill(x + 1, y, x + imageWidth - 1, y + imageHeight, 0xFF11141A);
        graphics.fill(x, y + 1, x + imageWidth, y + imageHeight - 1, 0xFF11141A);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF4A5262); // верхний/левый блик
        graphics.fill(x + 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF1D212B); // нижняя/правая тень
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF2B303C); // основной фон

        // Верхняя плашка заголовка с оранжевым акцентом
        graphics.fill(x + 28, y + 4, x + imageWidth - 6, y + 16, 0xFF1F242E);
        graphics.fill(x + 28, y + 15, x + imageWidth - 6, y + 16, 0xFFE88A1A);

        // Разделитель между рабочей зоной машины и инвентарём
        int splitY = y + imageHeight - 97;
        graphics.fill(x + 6, splitY, x + imageWidth - 6, splitY + 1, 0xFF181B24);
        graphics.fill(x + 6, splitY + 1, x + imageWidth - 6, splitY + 2, 0xFF424959);

        // Заклёпки по углам корпуса
        drawRivet(graphics, x + 5, y + 5);
        drawRivet(graphics, x + imageWidth - 7, y + 5);
        drawRivet(graphics, x + 5, y + imageHeight - 7);
        drawRivet(graphics, x + imageWidth - 7, y + imageHeight - 7);

        // Объёмные слоты с тенью и бликом
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            graphics.fill(sx, sy, sx + 18, sy + 18, 0xFF14171F);
            graphics.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFF4C5466);
            graphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF232833);
        }

        // Батарея энергии слева (контакт сверху + корпус + шкала)
        graphics.fill(x + 14, y + 13, x + 20, y + 15, 0xFF7D8596);
        graphics.fill(x + 10, y + 15, x + 24, y + 71, 0xFF12151C);
        graphics.fill(x + 11, y + 16, x + 24, y + 71, 0xFF4C5466);
        graphics.fill(x + 11, y + 16, x + 23, y + 70, 0xFF181C24);

        int maxEnergyHeight = 52;
        int height = menu.type().capacity > 0 ? (int) ((long) maxEnergyHeight * menu.energy() / menu.type().capacity) : 0;
        if (height > 0) {
            int barTop = y + 69 - height;
            graphics.fill(x + 12, barTop, x + 22, y + 69, 0xFFE86A1A);
            graphics.fill(x + 12, barTop, x + 15, y + 69, 0xFFFF9E3B); // блик слева на шкале
        }
        // Деления на шкале энергии
        for (int i = 1; i < 4; i++) {
            int lineY = y + 17 + i * 13;
            graphics.fill(x + 12, lineY, x + 22, lineY + 1, 0x6612151C);
        }

        // Объёмная стрелка прогресса
        if (menu.type().kind != MachineType.Kind.OXYGEN) {
            int ax = x + 78;
            int ay = y + 36;
            // Фон стрелки
            drawArrow(graphics, ax, ay, 30, 0xFF181C24);
            // Заполнение стрелки
            int progWidth = (int) (30 * menu.progress());
            if (progWidth > 0) {
                drawArrow(graphics, ax, ay, progWidth, 0xFF2CE69B);
            }
        }
    }

    private void drawRivet(GuiGraphics graphics, int rx, int ry) {
        graphics.fill(rx, ry, rx + 2, ry + 2, 0xFF151820);
        graphics.fill(rx, ry, rx + 1, ry + 1, 0xFF6B7488);
    }

    private void drawArrow(GuiGraphics graphics, int x, int y, int width, int color) {
        int shaftWidth = Math.min(width, 20);
        if (shaftWidth > 0) {
            graphics.fill(x, y + 5, x + shaftWidth, y + 11, color);
        }
        if (width > 20) {
            int headProgress = width - 20;
            for (int i = 0; i < headProgress && i < 10; i++) {
                int halfHeight = 7 - (i * 7 / 10);
                graphics.fill(x + 20 + i, y + 8 - halfHeight, x + 21 + i, y + 8 + halfHeight + 1, color);
            }
        }
    }
}
