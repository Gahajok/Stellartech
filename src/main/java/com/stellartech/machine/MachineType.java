package com.stellartech.machine;

import com.stellartech.ModRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;

public enum MachineType {
    COAL_GENERATOR("coal_generator", Kind.GENERATOR, 40_000),
    SOLAR_PANEL("solar_panel", Kind.SOLAR, 4_000),
    FUSION_REACTOR("fusion_reactor", Kind.GENERATOR, 1_000_000),
    CRUSHER("crusher", Kind.PROCESSOR, 20_000),
    COMPRESSOR("compressor", Kind.PROCESSOR, 20_000),
    REFINERY("refinery", Kind.PROCESSOR, 40_000),
    OXYGEN_FILLER("oxygen_filler", Kind.PROCESSOR, 20_000),
    OXYGEN_GENERATOR("oxygen_generator", Kind.OXYGEN, 40_000);

    public enum Kind { GENERATOR, SOLAR, PROCESSOR, OXYGEN }

    public final String id;
    public final Kind kind;
    public final int capacity;

    MachineType(String id, Kind kind, int capacity) {
        this.id = id;
        this.kind = kind;
        this.capacity = capacity;
    }

    public boolean producesEnergy() {
        return kind == Kind.GENERATOR || kind == Kind.SOLAR;
    }

    /** Энергия в тик, которую даёт генератор. */
    public int output() {
        return switch (this) {
            case COAL_GENERATOR -> 40;
            case SOLAR_PANEL -> 10;
            case FUSION_REACTOR -> 500;
            default -> 0;
        };
    }

    /** Сколько тиков горит один предмет в генераторе; 0 — не топливо. */
    public int burnTime(ItemStack stack) {
        if (this == COAL_GENERATOR) {
            return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
        }
        if (this == FUSION_REACTOR && stack.is(ModRegistry.HELIUM3.get())) {
            return 2400;
        }
        return 0;
    }

    /** Результат переработки одного предмета; EMPTY — не перерабатывается. */
    public ItemStack result(ItemStack in) {
        if (in.isEmpty()) {
            return ItemStack.EMPTY;
        }
        switch (this) {
            case CRUSHER:
                if (in.is(ModRegistry.RAW_TITANIUM.get())) return new ItemStack(ModRegistry.TITANIUM_DUST.get(), 2);
                if (in.is(Items.RAW_IRON)) return new ItemStack(ModRegistry.IRON_DUST.get(), 2);
                if (in.is(Items.RAW_COPPER)) return new ItemStack(ModRegistry.COPPER_DUST.get(), 2);
                if (in.is(Items.RAW_GOLD)) return new ItemStack(ModRegistry.GOLD_DUST.get(), 2);
                if (in.is(Items.COBBLESTONE)) return new ItemStack(Items.GRAVEL);
                if (in.is(Items.GRAVEL)) return new ItemStack(Items.SAND);
                break;
            case COMPRESSOR:
                if (in.is(Items.IRON_INGOT)) return new ItemStack(ModRegistry.IRON_PLATE.get());
                if (in.is(ModRegistry.TITANIUM_INGOT.get())) return new ItemStack(ModRegistry.TITANIUM_PLATE.get());
                break;
            case REFINERY:
                if (in.is(ModRegistry.FUEL_MIX_CANISTER.get())) return new ItemStack(ModRegistry.FUEL_CANISTER.get());
                break;
            case OXYGEN_FILLER:
                if (in.is(ModRegistry.OXYGEN_TANK.get()) && in.getDamageValue() > 0) {
                    return new ItemStack(ModRegistry.OXYGEN_TANK.get());
                }
                break;
            default:
                break;
        }
        return ItemStack.EMPTY;
    }

    public boolean accepts(ItemStack stack) {
        return switch (kind) {
            case GENERATOR -> burnTime(stack) > 0;
            case PROCESSOR -> !result(stack).isEmpty();
            default -> false;
        };
    }
}
