package com.divnectar.createblockchain.block;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.entity.CurrencyMinerBlockEntity;
import com.divnectar.createblockchain.item.ModItems;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(CreateBlockchain.MODID, Registries.BLOCK);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(CreateBlockchain.MODID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<Block> CURRENCY_MINER = BLOCKS.register("currency_miner",
            () -> new CurrencyMinerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0f)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));

    // Block item registered on ModItems.ITEMS so it appears in the item registry
    public static final RegistrySupplier<BlockItem> CURRENCY_MINER_ITEM = ModItems.ITEMS.register("currency_miner",
            () -> new BlockItem(CURRENCY_MINER.get(), new Item.Properties()));

    @SuppressWarnings("unchecked")
    public static final RegistrySupplier<BlockEntityType<CurrencyMinerBlockEntity>> CURRENCY_MINER_BE =
            (RegistrySupplier<BlockEntityType<CurrencyMinerBlockEntity>>) (RegistrySupplier<?>)
            BLOCK_ENTITIES.register("currency_miner_be", () ->
                    BlockEntityType.Builder.of(CurrencyMinerBlockEntity::new, CURRENCY_MINER.get()).build(null));

    public static void register() {
        BLOCKS.register();
        BLOCK_ENTITIES.register();
    }
}
