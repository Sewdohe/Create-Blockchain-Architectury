package com.divnectar.createblockchain.fabric.client;

import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.client.CurrencyMinerRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

public class CreateBlockchainFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlocks.CURRENCY_MINER_BE.get(), CurrencyMinerRenderer::new);
    }
}
