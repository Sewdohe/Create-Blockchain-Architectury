package com.divnectar.createblockchain.neoforge.datagen;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.ModBlocks;
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        MechanicalCraftingRecipeBuilder.shapedRecipe(ModBlocks.CURRENCY_MINER.get())
                .patternLine("AAAAAA")
                .patternLine("ABEEBA")
                .patternLine("AILCIA")
                .patternLine("ABWWBA")
                .patternLine("AAAAAA")
                .key('A', BuiltInRegistries.ITEM.get(ResourceLocation.parse("create:andesite_alloy")))
                .key('B', BuiltInRegistries.ITEM.get(ResourceLocation.parse("create:brass_casing")))
                .key('E', BuiltInRegistries.ITEM.get(ResourceLocation.parse("create:electron_tube")))
                .key('L', BuiltInRegistries.ITEM.get(ResourceLocation.parse("create:redstone_link")))
                .key('C', BuiltInRegistries.ITEM.get(ResourceLocation.parse("numismatics:crown")))
                .key('I', BuiltInRegistries.ITEM.get(ResourceLocation.parse("createaddition:iron_wire")))
                .key('W', BuiltInRegistries.ITEM.get(ResourceLocation.parse("createaddition:copper_wire")))
                .build(output, ResourceLocation.fromNamespaceAndPath(CreateBlockchain.MODID,
                        "mechanical_crafting/currency_miner"));
    }
}
