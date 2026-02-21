package com.divnectar.createblockchain.neoforge;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.client.CurrencyMinerRenderer;
import com.divnectar.createblockchain.neoforge.block.NeoForgeModBlocks;
import com.divnectar.createblockchain.neoforge.config.NeoForgeConfig;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluidTypes;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluids;
import com.divnectar.createblockchain.neoforge.item.NeoForgeModItems;
import com.divnectar.createblockchain.neoforge.setup.ModLootModifiers;
import com.divnectar.createblockchain.neoforge.util.CapabilityRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(CreateBlockchain.MODID)
public class CreateBlockchainNeoForge {

    public CreateBlockchainNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        // 1. Bind NeoForge config suppliers to CommonConfig before anything reads config values
        NeoForgeConfig.bindToCommon();
        modContainer.registerConfig(ModConfig.Type.COMMON, NeoForgeConfig.SPEC);

        // 2. Force-load NeoForge-specific classes so their static entries are added to the
        //    common DeferredRegisters (ModItems.ITEMS, ModBlocks.BLOCKS) before register() is called.
        NeoForgeModFluidTypes.init();
        NeoForgeModFluids.init();
        NeoForgeModItems.init();
        NeoForgeModBlocks.init();

        // 3. Register all common content (calls .register() on each DeferredRegister)
        CreateBlockchain.init();

        // 4. Register NeoForge-only DeferredRegisters
        NeoForgeModFluidTypes.register();
        NeoForgeModFluids.register();
        ModLootModifiers.register();

        // 5. NeoForge event listeners
        modEventBus.register(new CapabilityRegistry());

        // 6. Client-only: register GeckoLib block entity renderer
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(this::registerRenderers);
        }
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocks.CURRENCY_MINER_BE.get(), CurrencyMinerRenderer::new);
    }
}
