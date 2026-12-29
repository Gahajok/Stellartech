package com.stellartech;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(StellarTech.MODID)
public class StellarTech {
    public static final String MODID = "stellartech";
    public static final ResourceKey<Level> MOON =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(MODID, "moon"));

    public StellarTech() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.BLOCKS.register(bus);
        ModRegistry.ITEMS.register(bus);
        ModRegistry.BLOCK_ENTITIES.register(bus);
        ModRegistry.MENUS.register(bus);
        ModRegistry.ENTITIES.register(bus);
        ModRegistry.FEATURES.register(bus);
        ModRegistry.TABS.register(bus);
    }
}
