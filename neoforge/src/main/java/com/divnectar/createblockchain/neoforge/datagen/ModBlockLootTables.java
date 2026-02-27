package com.divnectar.createblockchain.neoforge.datagen;

import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.item.ModItems;
import dev.ithundxr.createnumismatics.content.backend.Coin;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Collections;
import java.util.List;

public class ModBlockLootTables extends BlockLootSubProvider {

    public ModBlockLootTables(HolderLookup.Provider provider) {
        super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), provider);
    }

    @Override
    protected void generate() {
        this.add(ModBlocks.MINING_CORE_GEODE.get(),
                (block) -> createSingleItemTable(ModItems.MINING_CORE.get()));

        this.dropSelf(ModBlocks.CURRENCY_MINER.get());

        this.add(ModBlocks.PIGGY_BANK.get(),
                createPiggyBankLootTable(Coin.SPUR.asStack().getItem()));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                ModBlocks.CURRENCY_MINER.get(),
                ModBlocks.MINING_CORE_GEODE.get(),
                ModBlocks.PIGGY_BANK.get()
        );
    }

    private LootTable.Builder createPiggyBankLootTable(ItemLike coinItem) {
        return LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.01f))
                        .add(LootItem.lootTableItem(coinItem))
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(250.0f))))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.09f))
                        .add(LootItem.lootTableItem(coinItem))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(151.0f, 249.0f))))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.30f))
                        .add(LootItem.lootTableItem(coinItem))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(51.0f, 150.0f))))
                .withPool(LootPool.lootPool()
                        .when(LootItemRandomChanceCondition.randomChance(0.60f))
                        .add(LootItem.lootTableItem(coinItem))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(6.0f, 50.0f))));
    }
}
