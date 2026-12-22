package me.moonscenty.honeyengine;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(HoneyEngine.MODID)
public class HoneyEngine {
    public static final String MODID = "honeyengine";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredBlock<HoneyEngineBlock> HONEY_ENGINE = BLOCKS.registerBlock("honey_engine", HoneyEngineBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(2.0F).sound(SoundType.METAL));

    public static final DeferredItem<HoneyEngineItem> HONEY_ENGINE_ITEM = ITEMS.registerItem("honey_engine",
            properties -> new HoneyEngineItem(HONEY_ENGINE.get(), properties));

    public static final Supplier<BlockEntityType<HoneyEngineBlockEntity>> HONEY_ENGINE_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register("honey_engine",
            () -> BlockEntityType.Builder.of(HoneyEngineBlockEntity::new, HONEY_ENGINE.get()).build(null));

    public HoneyEngine(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);

        modEventBus.addListener(HoneyEngine::registerCapabilities);
        modEventBus.addListener(HoneyEngine::addToCreativeTabs);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HONEY_ENGINE_BLOCK_ENTITY.get(), (engine, side) -> engine.getItemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HONEY_ENGINE_BLOCK_ENTITY.get(), (engine, side) -> engine.getFluidHandler());
        // The energy capability is left out on purpose: exposing it would let cables pull FE out of the engine
        // and carry it to machines other than the supported ones.
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(HONEY_ENGINE_ITEM);
        }
    }
}
