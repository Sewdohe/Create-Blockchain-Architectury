package com.divnectar.createblockchain.config;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Holds config values for use in common code.
 * Default values match the NeoForge config defaults.
 * On NeoForge, each supplier is replaced by the live ModConfigSpec value.
 * On Fabric, defaults are used until a Fabric config system is added.
 */
public class CommonConfig {

    // --- Mining ---
    public static IntSupplier BASE_ENERGY_PER_COIN     = () -> 830000;
    public static IntSupplier DIFFICULTY_BONUS         = () -> 10000;
    public static IntSupplier DIFFICULTY_INTERVAL      = () -> 110;
    public static IntSupplier MAX_ENERGY_CONSUMPTION   = () -> 4096;
    public static IntSupplier ENERGY_CAPACITY          = () -> 100000;
    public static Supplier<String> COIN_TO_GENERATE    = () -> "SPUR";

    // --- Heat & Cooling ---
    public static IntSupplier HEAT_GENERATION_RATE = () -> 2;
    public static IntSupplier PASSIVE_COOLING_RATE  = () -> 1;
    public static IntSupplier ACTIVE_COOLING_RATE   = () -> 4;
    public static IntSupplier OVERHEAT_THRESHOLD    = () -> 95;
    public static IntSupplier COOLDOWN_THRESHOLD    = () -> 75;

    // --- Durability ---
    public static IntSupplier DURABILITY_DAMAGE_STANDARD = () -> 1;
    public static IntSupplier DURABILITY_DAMAGE_WATER    = () -> 2;

    // --- Constants (not configurable) ---
    public static final int MAX_COOLANT_MB = 4000;
    public static final int MINING_CORE_MAX_DAMAGE = 1000;
}
