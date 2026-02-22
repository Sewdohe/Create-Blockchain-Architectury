package com.divnectar.createblockchain.block;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.entity.CurrencyMinerBlockEntity;
import com.divnectar.createblockchain.block.entity.MiningCoreGeodeBlockEntity;
import com.divnectar.createblockchain.block.entity.PiggyBankBlockEntity;
import com.divnectar.createblockchain.item.ModItems;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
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

    public static final RegistrySupplier<Block> MINING_CORE_GEODE = BLOCKS.register("mining_core_geode",
            () -> new MiningCoreGeodeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(3.0f, 6.0f)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()
                    .lightLevel(state -> 4)));

    public static final RegistrySupplier<Block> PIGGY_BANK = BLOCKS.register("piggy_bank",
            () -> new PiggyBankBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_PINK)
                    .strength(1.0f)
                    .sound(SoundType.DECORATED_POT)
                    .noOcclusion()));

    // Block items registered on ModItems.ITEMS so they appear in the item registry
    public static final RegistrySupplier<BlockItem> CURRENCY_MINER_ITEM = ModItems.ITEMS.register("currency_miner",
            () -> new BlockItem(CURRENCY_MINER.get(), new Item.Properties()));

    public static final RegistrySupplier<BlockItem> MINING_CORE_GEODE_ITEM = ModItems.ITEMS.register("mining_core_geode",
            () -> new BlockItem(MINING_CORE_GEODE.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistrySupplier<BlockItem> PIGGY_BANK_ITEM = ModItems.ITEMS.register("piggy_bank",
            () -> new BlockItem(PIGGY_BANK.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistrySupplier<BlockEntityType<MiningCoreGeodeBlockEntity>> MINING_CORE_GEODE_BE =
            BLOCK_ENTITIES.register("mining_core_geode_be", () ->
                    BlockEntityType.Builder.of(MiningCoreGeodeBlockEntity::new, MINING_CORE_GEODE.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<CurrencyMinerBlockEntity>> CURRENCY_MINER_BE =
            BLOCK_ENTITIES.register("currency_miner_be", () ->
                    BlockEntityType.Builder.of(CurrencyMinerBlockEntity::new, CURRENCY_MINER.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<PiggyBankBlockEntity>> PIGGY_BANK_BE =
            BLOCK_ENTITIES.register("piggy_bank_be", () ->
                    BlockEntityType.Builder.of(PiggyBankBlockEntity::new, PIGGY_BANK.get()).build(null));

    public static void register() {
        BLOCKS.register();
        BLOCK_ENTITIES.register();
    }
}
