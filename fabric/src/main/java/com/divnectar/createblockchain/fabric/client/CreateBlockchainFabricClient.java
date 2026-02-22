package com.divnectar.createblockchain.fabric.client;

import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.client.CurrencyMinerRenderer;
import com.divnectar.createblockchain.client.MiningCoreGeodeRenderer;
import com.divnectar.createblockchain.client.PiggyBankRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class CreateBlockchainFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlocks.CURRENCY_MINER_BE.get(), CurrencyMinerRenderer::new);
        BlockEntityRenderers.register(ModBlocks.PIGGY_BANK_BE.get(), PiggyBankRenderer::new);
        BlockEntityRenderers.register(ModBlocks.MINING_CORE_GEODE_BE.get(), MiningCoreGeodeRenderer::new);
    }
}
