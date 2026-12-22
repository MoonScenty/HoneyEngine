package me.moonscenty.honeyengine.gametest;

import cy.jdkdigital.productivebees.ProductiveBeesConfig;
import cy.jdkdigital.productivebees.common.block.entity.HoneyGeneratorBlockEntity;
import cy.jdkdigital.productivebees.init.ModBlocks;
import cy.jdkdigital.productivebees.init.ModFluids;
import cy.jdkdigital.productivelib.registry.LibItems;
import me.moonscenty.honeyengine.HoneyEngine;
import me.moonscenty.honeyengine.HoneyEngineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HoneyEngine.MODID)
@PrefixGameTestTemplate(false)
public class HoneyEngineGameTests {
    private static final BlockPos ENGINE = new BlockPos(2, 2, 2);
    private static final BlockPos GENERATOR = new BlockPos(0, 2, 0);
    private static final int HONEY = 5000;

    @GameTest(template = "empty")
    public static void powersPoweredCentrifuge(GameTestHelper helper) {
        assertPowers(helper, ModBlocks.POWERED_CENTRIFUGE.get());
    }

    @GameTest(template = "empty")
    public static void powersHeatedCentrifuge(GameTestHelper helper) {
        assertPowers(helper, ModBlocks.HEATED_CENTRIFUGE.get());
    }

    @GameTest(template = "empty")
    public static void powersIncubator(GameTestHelper helper) {
        assertPowers(helper, ModBlocks.INCUBATOR.get());
    }

    @GameTest(template = "empty")
    public static void powersBreedingChamber(GameTestHelper helper) {
        assertPowers(helper, ModBlocks.BREEDING_CHAMBER.get());
    }

    /** The Honey Generator accepts FE from any side, which makes it a valid stand-in for any other FE block. */
    @GameTest(template = "empty")
    public static void doesNotPowerOtherBlocks(GameTestHelper helper) {
        HoneyGeneratorBlockEntity engine = placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        BlockPos other = ENGINE.east();
        helper.setBlock(other, ModBlocks.HONEY_GENERATOR.get());
        helper.assertTrue(energyAt(helper, other).canReceive(), "Control block must accept FE");
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(engine.energyHandler.getEnergyStored() > 0, "Engine should have generated FE");
            helper.assertValueEqual(energyAt(helper, other).getEnergyStored(), 0, "FE in unsupported block");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void doesNotExposeEnergy(GameTestHelper helper) {
        placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        for (Direction side : Direction.values()) {
            helper.assertTrue(helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(ENGINE), side) == null,
                    "Engine must not expose FE on side " + side);
        }
        helper.assertTrue(helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(ENGINE), Direction.UP) != null,
                "Engine should accept honey from pipes");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void matchesHoneyGenerator(GameTestHelper helper) {
        assertMatchesGenerator(helper, 0, 0);
    }

    @GameTest(template = "empty")
    public static void matchesHoneyGeneratorWithUpgrades(GameTestHelper helper) {
        assertMatchesGenerator(helper, 1, 1);
    }

    /** Runs alone in its batch because it changes the global config. */
    @GameTest(template = "empty", batch = "config")
    public static void followsProductiveBeesConfig(GameTestHelper helper) {
        int powerGen = ProductiveBeesConfig.GENERAL.generatorPowerGen.get();
        int honeyUse = ProductiveBeesConfig.GENERAL.generatorHoneyUse.get();
        HoneyGeneratorBlockEntity engine = placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        try {
            ProductiveBeesConfig.GENERAL.generatorPowerGen.set(123);
            ProductiveBeesConfig.GENERAL.generatorHoneyUse.set(7);
            tick(helper, engine, 10);
            helper.assertValueEqual(engine.energyHandler.getEnergyStored(), 1230, "FE generated in 10 ticks");
            helper.assertValueEqual(HONEY - engine.fluidHandler.getFluidAmount(), 70, "honey used in 10 ticks");
        } finally {
            ProductiveBeesConfig.GENERAL.generatorPowerGen.set(powerGen);
            ProductiveBeesConfig.GENERAL.generatorHoneyUse.set(honeyUse);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void survivesSaveAndLoad(GameTestHelper helper) {
        HoneyGeneratorBlockEntity engine = placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        engine.energyHandler.receiveEnergy(4321, false);
        var registries = helper.getLevel().registryAccess();
        BlockEntity loaded = BlockEntity.loadStatic(engine.getBlockPos(), engine.getBlockState(), engine.saveWithFullMetadata(registries), registries);
        helper.assertTrue(loaded instanceof HoneyEngineBlockEntity, "Should load as a Honey Engine, got " + loaded);
        HoneyEngineBlockEntity copy = (HoneyEngineBlockEntity) loaded;
        helper.assertValueEqual(copy.energyHandler.getEnergyStored(), 4321, "FE after reload");
        helper.assertValueEqual(copy.fluidHandler.getFluidAmount(), HONEY, "honey after reload");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void opensMenu(GameTestHelper helper) {
        HoneyGeneratorBlockEntity engine = placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(engine.getBlockPos().getCenter());
        AbstractContainerMenu menu = engine.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu != null && menu.stillValid(player), "Menu should open and stay valid");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void recipeAndLootExist(GameTestHelper helper) {
        var id = HoneyEngine.HONEY_ENGINE.getId();
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(id).isPresent(), "Recipe should load");
        helper.setBlock(ENGINE, HoneyEngine.HONEY_ENGINE.get());
        helper.getLevel().destroyBlock(helper.absolutePos(ENGINE), true);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(HoneyEngine.HONEY_ENGINE_ITEM.get(), ENGINE, 2));
    }

    private static void assertPowers(GameTestHelper helper, Block machine) {
        placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        helper.setBlock(ENGINE.east(), machine);
        helper.succeedWhen(() -> helper.assertTrue(energyAt(helper, ENGINE.east()).getEnergyStored() > 0, "Machine should receive FE"));
    }

    private static void assertMatchesGenerator(GameTestHelper helper, int timeUpgrades, int productivityUpgrades) {
        HoneyGeneratorBlockEntity engine = placeFuelled(helper, ENGINE, HoneyEngine.HONEY_ENGINE.get());
        HoneyGeneratorBlockEntity generator = placeFuelled(helper, GENERATOR, ModBlocks.HONEY_GENERATOR.get());
        for (HoneyGeneratorBlockEntity blockEntity : new HoneyGeneratorBlockEntity[] {engine, generator}) {
            if (timeUpgrades > 0) {
                blockEntity.getUpgradeHandler().setStackInSlot(0, new ItemStack(LibItems.UPGRADE_TIME.get(), timeUpgrades));
            }
            if (productivityUpgrades > 0) {
                blockEntity.getUpgradeHandler().setStackInSlot(1, new ItemStack(LibItems.UPGRADE_PRODUCTIVITY.get(), productivityUpgrades));
            }
            tick(helper, blockEntity, 100);
        }
        helper.assertTrue(engine.energyHandler.getEnergyStored() > 0, "Engine should have generated FE");
        helper.assertValueEqual(engine.energyHandler.getEnergyStored(), generator.energyHandler.getEnergyStored(), "FE generated");
        helper.assertValueEqual(engine.fluidHandler.getFluidAmount(), generator.fluidHandler.getFluidAmount(), "honey left");
        helper.succeed();
    }

    private static void tick(GameTestHelper helper, HoneyGeneratorBlockEntity blockEntity, int ticks) {
        for (int i = 0; i < ticks; i++) {
            HoneyGeneratorBlockEntity.tick(helper.getLevel(), blockEntity.getBlockPos(), blockEntity.getBlockState(), blockEntity);
        }
    }

    private static HoneyGeneratorBlockEntity placeFuelled(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block);
        HoneyGeneratorBlockEntity blockEntity = helper.getBlockEntity(pos);
        blockEntity.fluidHandler.fill(new FluidStack(ModFluids.HONEY.get(), HONEY), IFluidHandler.FluidAction.EXECUTE);
        return blockEntity;
    }

    private static IEnergyStorage energyAt(GameTestHelper helper, BlockPos pos) {
        IEnergyStorage energy = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(pos), Direction.WEST);
        helper.assertTrue(energy != null, "Block at " + pos + " should have FE storage");
        return energy;
    }
}
