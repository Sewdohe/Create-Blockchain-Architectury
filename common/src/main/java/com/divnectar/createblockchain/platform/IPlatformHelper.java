package com.divnectar.createblockchain.platform;

import net.minecraft.world.level.material.Fluid;

/**
 * Platform-specific helpers loaded via ServiceLoader.
 * Each platform provides its own implementation.
 */
public interface IPlatformHelper {

    /**
     * Returns true if the given fluid is the Cryotheum Coolant registered by this mod.
     * On Fabric (where the custom fluid may not be registered), always returns false.
     */
    boolean isCryotheumFluid(Fluid fluid);
}
