package com.divnectar.createblockchain.item;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.config.CommonConfig;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(CreateBlockchain.MODID, Registries.ITEM);

    public static final RegistrySupplier<Item> MINING_CORE = ITEMS.register("mining_core",
            () -> new Item(new Item.Properties()
                    .rarity(Rarity.RARE)
                    .stacksTo(1)
                    .durability(CommonConfig.MINING_CORE_MAX_DAMAGE)));

    public static void register() {
        ITEMS.register();
    }
}
