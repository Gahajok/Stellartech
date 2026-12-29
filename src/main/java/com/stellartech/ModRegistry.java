package com.stellartech;

import com.stellartech.item.HintBlockItem;
import com.stellartech.item.HintItem;
import com.stellartech.item.OxygenTankItem;
import com.stellartech.item.RocketItem;
import com.stellartech.item.SpaceArmorMaterial;
import com.stellartech.machine.CableBlock;
import com.stellartech.machine.MachineBlock;
import com.stellartech.machine.MachineBlockEntity;
import com.stellartech.machine.MachineMenu;
import com.stellartech.machine.MachineType;
import com.stellartech.rocket.RocketEntity;
import com.stellartech.world.CraterFeature;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, StellarTech.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, StellarTech.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, StellarTech.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, StellarTech.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, StellarTech.MODID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, StellarTech.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StellarTech.MODID);

    // ---------- Blocks ----------
    public static final RegistryObject<Block> TITANIUM_ORE = block("titanium_ore", () -> new Block(stone(3.0F)));
    public static final RegistryObject<Block> DEEPSLATE_TITANIUM_ORE = block("deepslate_titanium_ore", () -> new Block(stone(4.5F).sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> MOON_STONE = block("moon_stone", () -> new Block(stone(1.5F)));
    public static final RegistryObject<Block> MOON_REGOLITH = block("moon_regolith", () -> new SandBlock(0x8A8A90,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(0.6F).sound(SoundType.SAND)));
    public static final RegistryObject<Block> MOON_TITANIUM_ORE = block("moon_titanium_ore", () -> new Block(stone(3.0F)));
    public static final RegistryObject<Block> HELIUM_ORE = block("helium_ore", () -> new Block(stone(3.0F).lightLevel(s -> 5)));
    public static final RegistryObject<Block> CABLE = block("cable", () -> new CableBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(SoundType.WOOL).noOcclusion()));

    public static final List<RegistryObject<Block>> MACHINES = new ArrayList<>();
    static {
        for (MachineType type : MachineType.values()) {
            MACHINES.add(block(type.id, () -> new MachineBlock(type,
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                            .sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion())));
        }
    }

    // ---------- Items ----------
    public static final RegistryObject<Item> RAW_TITANIUM = item("raw_titanium");
    public static final RegistryObject<Item> TITANIUM_DUST = item("titanium_dust");
    public static final RegistryObject<Item> TITANIUM_INGOT = item("titanium_ingot");
    public static final RegistryObject<Item> TITANIUM_PLATE = item("titanium_plate");
    public static final RegistryObject<Item> IRON_DUST = item("iron_dust");
    public static final RegistryObject<Item> IRON_PLATE = item("iron_plate");
    public static final RegistryObject<Item> COPPER_DUST = item("copper_dust");
    public static final RegistryObject<Item> GOLD_DUST = item("gold_dust");
    public static final RegistryObject<Item> CIRCUIT = item("circuit");
    public static final RegistryObject<Item> MACHINE_FRAME = item("machine_frame");
    public static final RegistryObject<Item> EMPTY_CANISTER = item("empty_canister");
    public static final RegistryObject<Item> FUEL_MIX_CANISTER = ITEMS.register("fuel_mix_canister", () -> new HintItem(new Item.Properties()));
    public static final RegistryObject<Item> FUEL_CANISTER = ITEMS.register("fuel_canister", () -> new HintItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> HELIUM3 = ITEMS.register("helium3", () -> new HintItem(new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_TANK = ITEMS.register("oxygen_tank", () -> new OxygenTankItem(new Item.Properties().durability(600)));
    public static final RegistryObject<Item> ROCKET = ITEMS.register("rocket", () -> new RocketItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SPACE_HELMET = armor("space_helmet", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> SPACE_CHESTPLATE = armor("space_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> SPACE_LEGGINGS = armor("space_leggings", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> SPACE_BOOTS = armor("space_boots", ArmorItem.Type.BOOTS);

    // ---------- Other ----------
    public static final RegistryObject<BlockEntityType<MachineBlockEntity>> MACHINE_BE = BLOCK_ENTITIES.register("machine",
            () -> BlockEntityType.Builder.of(MachineBlockEntity::new,
                    MACHINES.stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));

    public static final RegistryObject<MenuType<MachineMenu>> MACHINE_MENU = MENUS.register("machine",
            () -> IForgeMenuType.create(MachineMenu::new));

    public static final RegistryObject<EntityType<RocketEntity>> ROCKET_ENTITY = ENTITIES.register("rocket",
            () -> EntityType.Builder.<RocketEntity>of(RocketEntity::new, MobCategory.MISC)
                    .sized(1.0F, 2.75F).clientTrackingRange(10).updateInterval(1).build("rocket"));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> CRATER = FEATURES.register("crater",
            () -> new CraterFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.stellartech"))
            .icon(() -> new ItemStack(ROCKET.get()))
            .displayItems((params, output) -> ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
            .build());

    private static BlockBehaviour.Properties stone(float hardness) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(hardness, 6.0F)
                .sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = BLOCKS.register(name, supplier);
        ITEMS.register(name, () -> new HintBlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static RegistryObject<Item> item(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<Item> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(SpaceArmorMaterial.INSTANCE, type, new Item.Properties()));
    }

    private ModRegistry() {}
}
