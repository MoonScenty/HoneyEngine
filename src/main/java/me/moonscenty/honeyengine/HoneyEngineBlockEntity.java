package me.moonscenty.honeyengine;

import cy.jdkdigital.productivebees.common.block.entity.HoneyGeneratorBlockEntity;
import cy.jdkdigital.productivebees.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * A Honey Generator that only powers the Productive Bees machines.
 * <p>
 * Generation is inherited, so {@code generatorPowerGen}, {@code generatorHoneyUse} and the upgrade settings
 * of the Productive Bees config apply to this block as well.
 */
public class HoneyEngineBlockEntity extends HoneyGeneratorBlockEntity {
    /** Same per-machine output limit as the Honey Generator, which has it hardcoded. */
    private static final int MAX_OUTPUT_PER_TICK = 100;

    public HoneyEngineBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    /** The parent constructor always passes the Honey Generator's type, so it has to be replaced here. */
    @Override
    public BlockEntityType<?> getType() {
        return HoneyEngine.HONEY_ENGINE_BLOCK_ENTITY.get();
    }

    @Override
    public Component getName() {
        return Component.translatable(HoneyEngine.HONEY_ENGINE.get().getDescriptionId());
    }

    public static boolean canPower(BlockState state) {
        return state.is(ModBlocks.POWERED_CENTRIFUGE.get())
                || state.is(ModBlocks.HEATED_CENTRIFUGE.get())
                || state.is(ModBlocks.INCUBATOR.get())
                || state.is(ModBlocks.BREEDING_CHAMBER.get());
    }

    @Override
    public void sendOutPower(int ticks) {
        if (level == null || level.isClientSide) {
            return;
        }
        for (Direction direction : Direction.values()) {
            int available = Math.min(energyHandler.getEnergyStored(), MAX_OUTPUT_PER_TICK * ticks);
            if (available <= 0) {
                return;
            }
            BlockPos target = worldPosition.relative(direction);
            if (!level.isLoaded(target) || !canPower(level.getBlockState(target))) {
                continue;
            }
            IEnergyStorage machine = level.getCapability(Capabilities.EnergyStorage.BLOCK, target, direction.getOpposite());
            if (machine != null && machine.canReceive()) {
                int sent = machine.receiveEnergy(available, false);
                if (sent > 0) {
                    energyHandler.extractEnergy(sent, false);
                    setChanged();
                }
            }
        }
    }

    /** The parent caches every adjacent energy handler; {@link #sendOutPower} looks up its own targets instead. */
    @Override
    public void refreshConnectedTileEntityCache() {
    }
}
