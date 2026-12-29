package com.stellartech;

import com.stellartech.item.SpaceArmorMaterial;
import com.stellartech.rocket.RocketEntity;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Правила космоса: низкая гравитация, кислород, нельзя выйти из летящей ракеты. */
@Mod.EventBusSubscriber(modid = StellarTech.MODID)
public final class SpaceEvents {
    public static final String OXYGEN_UNTIL = "stellartech_oxygen_until";
    private static final UUID MOON_GRAVITY = UUID.fromString("6c0f3a52-9d0e-4b0b-9a51-2f6c1d7e8a41");

    @SubscribeEvent
    public static void gravity(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        AttributeInstance gravity = entity.getAttribute(ForgeMod.ENTITY_GRAVITY.get());
        if (gravity == null) {
            return;
        }
        boolean moon = entity.level().dimension() == StellarTech.MOON;
        boolean applied = gravity.getModifier(MOON_GRAVITY) != null;
        if (moon && !applied) {
            gravity.addTransientModifier(new AttributeModifier(MOON_GRAVITY, "Moon gravity", -0.7,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!moon && applied) {
            gravity.removeModifier(MOON_GRAVITY);
        }
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        if (event.getEntity().level().dimension() == StellarTech.MOON) {
            event.setDistance(event.getDistance() * 0.3F);
        }
    }

    @SubscribeEvent
    public static void breathing(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide
                || player.tickCount % 20 != 0 || player.level().dimension() != StellarTech.MOON
                || player.isCreative() || player.isSpectator() || !player.isAlive()) {
            return;
        }
        if (player.getPersistentData().getLong(OXYGEN_UNTIL) >= player.level().getGameTime()) {
            return; // рядом работает генератор кислорода
        }
        if (hasSuit(player)) {
            for (ItemStack stack : player.getInventory().items) {
                if (consumeAir(player, stack)) return;
            }
            for (ItemStack stack : player.getInventory().offhand) {
                if (consumeAir(player, stack)) return;
            }
        }
        player.displayClientMessage(Component.translatable("message.stellartech.no_oxygen")
                .withStyle(ChatFormatting.RED), true);
        player.hurt(player.damageSources().drown(), 2.0F);
    }

    private static boolean consumeAir(Player player, ItemStack stack) {
        if (!stack.is(ModRegistry.OXYGEN_TANK.get()) || stack.getDamageValue() >= stack.getMaxDamage()) {
            return false;
        }
        stack.setDamageValue(stack.getDamageValue() + 1);
        int left = stack.getMaxDamage() - stack.getDamageValue();
        if (left == 60 || left == 10) {
            player.displayClientMessage(Component.translatable("message.stellartech.low_oxygen", left)
                    .withStyle(ChatFormatting.GOLD), false);
        }
        return true;
    }

    public static boolean hasSuit(Player player) {
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof ArmorItem armor)
                    || armor.getMaterial() != SpaceArmorMaterial.INSTANCE) {
                return false;
            }
        }
        return true;
    }

    @SubscribeEvent
    public static void dismount(EntityMountEvent event) {
        if (event.isDismounting() && !event.getEntity().level().isClientSide && event.getEntityBeingMounted() instanceof RocketEntity rocket
                && rocket.isLaunched() && !rocket.isArriving() && !rocket.isRemoved()
                && event.getEntityMounting().isAlive()) {
            event.setCanceled(true);
        }
    }

    private SpaceEvents() {}
}
