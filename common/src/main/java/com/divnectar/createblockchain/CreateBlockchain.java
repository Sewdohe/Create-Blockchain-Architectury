package com.divnectar.createblockchain;

import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.item.ModCreativeModeTabs;
import com.divnectar.createblockchain.item.ModItems;
import com.divnectar.createblockchain.sound.ModSounds;

public class CreateBlockchain {

    public static final String MODID = "createblockchain";

    /**
     * Called from both platform entry points during mod init.
     * Registers all common DeferredRegisters with the Architectury registry system.
     */
    public static void init() {
        ModItems.register();
        ModBlocks.register();
        ModSounds.register();
        ModCreativeModeTabs.register();
    }
}
