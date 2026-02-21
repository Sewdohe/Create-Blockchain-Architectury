package com.divnectar.createblockchain.item;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.ModBlocks;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(CreateBlockchain.MODID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> BLOCKCHAIN_TAB =
            CREATIVE_MODE_TABS.register("createblockchain_tab", () ->
                    CreativeModeTab.builder()
                            .icon(() -> new ItemStack(ModBlocks.CURRENCY_MINER.get().asItem()))
                            .title(Component.translatable("creativetab.createblockchain_tab"))
                            .displayItems((params, output) -> {
                                output.accept(ModBlocks.CURRENCY_MINER.get());
                                output.accept(ModItems.MINING_CORE.get());
                            })
                            .build());

    public static void register() {
        CREATIVE_MODE_TABS.register();
    }
}
