package com.divnectar.createblockchain.neoforge.item;

import com.divnectar.createblockchain.item.ModItems;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluids;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class NeoForgeModItems {

    // Registered on the common ModItems.ITEMS DeferredRegister
    public static final RegistrySupplier<BucketItem> CRYOTHEUM_COOLANT_BUCKET =
            ModItems.ITEMS.register("cryotheum_coolant_bucket", () ->
                    new BucketItem(NeoForgeModFluids.SOURCE_CRYOTHEUM_COOLANT.get(),
                            new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final RegistrySupplier<Item> REMOTE_FINDER =
            ModItems.ITEMS.register("remote_finder", () ->
                    new RemoteFinderItem(new Item.Properties().stacksTo(1)));

    public static void init() { /* forces static field initialization */ }
}
