package com.divnectar.createblockchain.neoforge.fluid;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.neoforge.block.NeoForgeModBlocks;
import com.divnectar.createblockchain.neoforge.item.NeoForgeModItems;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

public class NeoForgeModFluids {

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(CreateBlockchain.MODID, Registries.FLUID);

    public static final RegistrySupplier<FlowingFluid> SOURCE_CRYOTHEUM_COOLANT =
            FLUIDS.register("cryotheum_coolant",
                    () -> new BaseFlowingFluid.Source(NeoForgeModFluids.CRYOTHEUM_COOLANT_PROPERTIES));

    public static final RegistrySupplier<FlowingFluid> FLOWING_CRYOTHEUM_COOLANT =
            FLUIDS.register("flowing_cryotheum_coolant",
                    () -> new BaseFlowingFluid.Flowing(NeoForgeModFluids.CRYOTHEUM_COOLANT_PROPERTIES));

    public static final BaseFlowingFluid.Properties CRYOTHEUM_COOLANT_PROPERTIES =
            new BaseFlowingFluid.Properties(
                    NeoForgeModFluidTypes.CRYOTHEUM_COOLANT_TYPE,
                    SOURCE_CRYOTHEUM_COOLANT,
                    FLOWING_CRYOTHEUM_COOLANT)
                    .slopeFindDistance(2)
                    .levelDecreasePerBlock(2)
                    .block(NeoForgeModBlocks.CRYOTHEUM_COOLANT_BLOCK)
                    .bucket(NeoForgeModItems.CRYOTHEUM_COOLANT_BUCKET);

    public static void init() { /* forces static field initialization */ }

    public static void register() {
        FLUIDS.register();
    }
}
