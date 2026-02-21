package com.divnectar.createblockchain.fabric;

import com.divnectar.createblockchain.CreateBlockchain;
import net.fabricmc.api.ModInitializer;

public class CreateBlockchainFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        CreateBlockchain.init();
    }
}
