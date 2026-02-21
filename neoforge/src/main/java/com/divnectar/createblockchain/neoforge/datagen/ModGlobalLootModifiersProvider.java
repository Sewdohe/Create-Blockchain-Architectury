package com.divnectar.createblockchain.neoforge.datagen;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.item.ModItems;
import com.divnectar.createblockchain.neoforge.loot.AddItemModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifiersProvider extends GlobalLootModifierProvider {

    public ModGlobalLootModifiersProvider(PackOutput output,
            CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, CreateBlockchain.MODID);
    }

    @Override
    protected void start() {
        add("miner_core_in_treasure", new AddItemModifier(new LootItemCondition[]{
                AnyOfCondition.anyOf(
                        LootTableIdCondition.builder(ResourceLocation.parse("minecraft:chests/buried_treasure")),
                        LootTableIdCondition.builder(ResourceLocation.parse("minecraft:chests/shipwreck_treasure")),
                        LootTableIdCondition.builder(ResourceLocation.parse("minecraft:chests/simple_dungeon")),
                        LootTableIdCondition.builder(ResourceLocation.parse("minecraft:chests/abandoned_mineshaft")),
                        LootTableIdCondition.builder(ResourceLocation.parse("minecraft:chests/desert_pyramid"))
                ).build(),
                LootItemRandomChanceCondition.randomChance(0.2f).build()
        }, new ItemStack(ModItems.MINING_CORE.get())));

        add("miner_core_in_trial_chambers", new AddItemModifier(new LootItemCondition[]{
                LootTableIdCondition.builder(
                        ResourceLocation.parse("minecraft:chests/trial_chambers/reward")
                ).build(),
                LootItemRandomChanceCondition.randomChance(0.2f).build()
        }, new ItemStack(ModItems.MINING_CORE.get())));
    }
}
