package com.divnectar.createblockchain.fabric.platform;

import com.divnectar.createblockchain.platform.IPlatformHelper;
import net.minecraft.world.level.material.Fluid;

public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public boolean isCryotheumFluid(Fluid fluid) {
        // Cryotheum Coolant is not yet implemented on Fabric.
        // Only water cooling is available on this platform.
        return false;
    }
}
