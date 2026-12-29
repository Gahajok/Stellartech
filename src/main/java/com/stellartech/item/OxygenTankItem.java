package com.stellartech.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 1 единица прочности = 1 секунда воздуха. Пустой баллон не ломается. */
public class OxygenTankItem extends Item {
    public OxygenTankItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false; // иначе два пустых баллона в верстаке дают бесплатный воздух
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int seconds = stack.getMaxDamage() - stack.getDamageValue();
        tooltip.add(Component.translatable("tooltip.stellartech.oxygen", seconds).withStyle(ChatFormatting.AQUA));
    }
}
