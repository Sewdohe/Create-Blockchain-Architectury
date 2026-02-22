package com.divnectar.createblockchain.neoforge;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.client.CurrencyMinerRenderer;
import com.divnectar.createblockchain.client.MiningCoreGeodeRenderer;
import com.divnectar.createblockchain.client.PiggyBankRenderer;
import com.divnectar.createblockchain.item.ModCreativeModeTabs;
import com.divnectar.createblockchain.neoforge.block.NeoForgeModBlocks;
import com.divnectar.createblockchain.neoforge.config.NeoForgeConfig;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluidTypes;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluids;
import com.divnectar.createblockchain.neoforge.item.NeoForgeModItems;
import com.divnectar.createblockchain.neoforge.item.RemoteFinderItem;
import com.divnectar.createblockchain.neoforge.setup.ModLootModifiers;
import com.divnectar.createblockchain.neoforge.util.CapabilityRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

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

        // 3. Register RemoteFinderItem data components (must be before CreateBlockchain.init())
        RemoteFinderItem.registerDataComponents(modEventBus);

        // 4. Register all common content (calls .register() on each DeferredRegister)
        CreateBlockchain.init();

        // 5. Register NeoForge-only DeferredRegisters
        // FluidTypes and LootModifiers use NeoForge-specific registries and need the event bus directly
        NeoForgeModFluidTypes.register(modEventBus);
        NeoForgeModFluids.register();
        ModLootModifiers.register(modEventBus);

        // 6. NeoForge event listeners
        modEventBus.register(new CapabilityRegistry());
        modEventBus.register(RemoteFinderItem.CapabilityHooks.class);

        // 7. Inject NeoForge-only items into the common creative tab
        modEventBus.addListener(this::addCreativeTabContents);

        // 8. Client-only: register GeckoLib block entity renderers
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(this::registerRenderers);
        }
    }

    private void addCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ModCreativeModeTabs.BLOCKCHAIN_TAB.getKey()) {
            event.accept(NeoForgeModItems.CRYOTHEUM_COOLANT_BUCKET.get());
            event.accept(NeoForgeModItems.REMOTE_FINDER.get());
        }
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlocks.CURRENCY_MINER_BE.get(), CurrencyMinerRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.PIGGY_BANK_BE.get(), PiggyBankRenderer::new);
        event.registerBlockEntityRenderer(ModBlocks.MINING_CORE_GEODE_BE.get(), MiningCoreGeodeRenderer::new);
    }
}
