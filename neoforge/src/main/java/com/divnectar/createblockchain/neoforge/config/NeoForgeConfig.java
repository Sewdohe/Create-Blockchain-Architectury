package com.divnectar.createblockchain.neoforge.config;

import com.divnectar.createblockchain.config.CommonConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public class NeoForgeConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue BASE_ENERGY_PER_COIN = BUILDER
            .comment("The base amount of FE required to mine one coin.")
            .defineInRange("baseEnergyPerCoin", 830000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue DIFFICULTY_BONUS = BUILDER
            .comment("Additional FE added to mining cost each time difficulty increases.")
            .defineInRange("difficultyBonus", 10000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue DIFFICULTY_INTERVAL = BUILDER
            .comment("Coins mined globally before mining cost increases.")
            .defineInRange("difficultyInterval", 110, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue MAX_ENERGY_CONSUMPTION = BUILDER
            .comment("Maximum FE the miner can consume per tick.")
            .defineInRange("maxEnergyConsumption", 4096, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue ENERGY_CAPACITY = BUILDER
            .comment("Total FE the miner can store internally.")
            .defineInRange("energyCapacity", 100000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.ConfigValue<String> COIN_TO_GENERATE = BUILDER
            .comment("Coin type to generate: SPUR, BEVEL, SPROCKET, COG, CROWN, or SUN.")
            .define("coinToGenerate", "SPUR");

    public static final ModConfigSpec.IntValue HEAT_GENERATION_RATE = BUILDER
            .comment("Heat units generated per tick while working.")
            .defineInRange("heatGenerationRate", 2, 0, 100);
    public static final ModConfigSpec.IntValue PASSIVE_COOLING_RATE = BUILDER
            .comment("Heat units lost per tick passively.")
            .defineInRange("passiveCoolingRate", 1, 0, 100);
    public static final ModConfigSpec.IntValue ACTIVE_COOLING_RATE = BUILDER
            .comment("Additional heat units lost per tick when using fluid coolant.")
            .defineInRange("activeCoolingRate", 4, 0, 100);
    public static final ModConfigSpec.IntValue OVERHEAT_THRESHOLD = BUILDER
            .comment("Heat % at which the miner shuts down.")
            .defineInRange("overheatThreshold", 95, 1, 100);
    public static final ModConfigSpec.IntValue COOLDOWN_THRESHOLD = BUILDER
            .comment("Heat % the miner must reach before restarting.")
            .defineInRange("cooldownThreshold", 75, 0, 94);

    public static final ModConfigSpec.IntValue DURABILITY_DAMAGE_STANDARD = BUILDER
            .comment("Durability damage per coin mined (standard/Cryotheum).")
            .defineInRange("durabilityDamageStandard", 1, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue DURABILITY_DAMAGE_WATER = BUILDER
            .comment("Durability damage per coin mined when using water coolant.")
            .defineInRange("durabilityDamageWater", 2, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    /**
     * Point all CommonConfig suppliers at the live NeoForge config values.
     * Call this once during mod construction.
     */
    public static void bindToCommon() {
        CommonConfig.BASE_ENERGY_PER_COIN     = BASE_ENERGY_PER_COIN::get;
        CommonConfig.DIFFICULTY_BONUS         = DIFFICULTY_BONUS::get;
        CommonConfig.DIFFICULTY_INTERVAL      = DIFFICULTY_INTERVAL::get;
        CommonConfig.MAX_ENERGY_CONSUMPTION   = MAX_ENERGY_CONSUMPTION::get;
        CommonConfig.ENERGY_CAPACITY          = ENERGY_CAPACITY::get;
        CommonConfig.COIN_TO_GENERATE         = COIN_TO_GENERATE::get;
        CommonConfig.HEAT_GENERATION_RATE     = HEAT_GENERATION_RATE::get;
        CommonConfig.PASSIVE_COOLING_RATE     = PASSIVE_COOLING_RATE::get;
        CommonConfig.ACTIVE_COOLING_RATE      = ACTIVE_COOLING_RATE::get;
        CommonConfig.OVERHEAT_THRESHOLD       = OVERHEAT_THRESHOLD::get;
        CommonConfig.COOLDOWN_THRESHOLD       = COOLDOWN_THRESHOLD::get;
        CommonConfig.DURABILITY_DAMAGE_STANDARD = DURABILITY_DAMAGE_STANDARD::get;
        CommonConfig.DURABILITY_DAMAGE_WATER  = DURABILITY_DAMAGE_WATER::get;
    }
}
