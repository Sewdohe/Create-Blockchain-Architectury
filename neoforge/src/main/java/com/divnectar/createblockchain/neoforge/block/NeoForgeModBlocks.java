package com.divnectar.createblockchain.neoforge.block;

import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluids;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class NeoForgeModBlocks {

    // Registered on the common ModBlocks.BLOCKS DeferredRegister
    public static final RegistrySupplier<LiquidBlock> CRYOTHEUM_COOLANT_BLOCK =
            ModBlocks.BLOCKS.register("cryotheum_coolant_block", () ->
                    new LiquidBlock(NeoForgeModFluids.SOURCE_CRYOTHEUM_COOLANT.get(),
                            BlockBehaviour.Properties.of()
                                    .noCollission()
                                    .strength(100f)
                                    .noLootTable()));

    public static void init() { /* forces static field initialization */ }
}
