package com.divnectar.createblockchain.neoforge.platform;

import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluids;
import com.divnectar.createblockchain.platform.IPlatformHelper;
import net.minecraft.world.level.material.Fluid;

public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public boolean isCryotheumFluid(Fluid fluid) {
        return NeoForgeModFluids.SOURCE_CRYOTHEUM_COOLANT.isPresent()
                && fluid == NeoForgeModFluids.SOURCE_CRYOTHEUM_COOLANT.get();
    }
}
