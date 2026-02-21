# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

Run from the `create_blockchain_architectury/` directory.

```bash
./gradlew :neoforge:build      # Build NeoForge JAR
./gradlew :fabric:build        # Build Fabric JAR
./gradlew :neoforge:runClient  # Launch NeoForge dev client
./gradlew :fabric:runClient    # Launch Fabric dev client
./gradlew :neoforge:runData    # Generate data assets (NeoForge)
./gradlew --refresh-dependencies
```

## Architecture

This is an **Architectury multi-platform mod** for Minecraft 1.21.1 targeting both NeoForge and Fabric.

### Module Layout

| Module | Purpose |
|--------|---------|
| `common/` | All platform-agnostic code — game logic, registrations, GeckoLib, Create API usage |
| `neoforge/` | NeoForge entry point, capabilities, fluids, config, loot modifiers, data gen |
| `fabric/` | Fabric entry point and client renderer registration |

### Key Design Decisions

**Storage is plain fields, not capability types.** `CurrencyMinerBlockEntity` stores energy as `int storedEnergy`, items as `NonNullList<ItemStack>`, and coolant as `Fluid + int`. NeoForge capability wrappers in `neoforge/util/CapabilityRegistry` delegate to the block entity's accessor methods.

**Config via supplier pattern.** `CommonConfig` holds `IntSupplier` fields with hardcoded defaults. `NeoForgeConfig.bindToCommon()` replaces each supplier with a live `ModConfigSpec.IntValue::get` reference on startup. Fabric uses defaults until a Fabric config system is added.

**Platform check via ServiceLoader.** `PlatformHelper` loads the `IPlatformHelper` implementation at runtime. NeoForge returns true for Cryotheum fluid checks; Fabric returns false.

**Cryotheum Coolant is NeoForge-only.** `NeoForgeModFluids`, `NeoForgeModFluidTypes`, `NeoForgeModBlocks.CRYOTHEUM_COOLANT_BLOCK`, and `NeoForgeModItems.CRYOTHEUM_COOLANT_BUCKET` live in `neoforge/`. On Fabric only water cooling is available.

**Loot modifiers and data gen are NeoForge-only.** `AddItemModifier`, `ModLootModifiers`, `ModDataGenerators`, `ModRecipeProvider`, and `ModGlobalLootModifiersProvider` all live in `neoforge/`.

### Registration Flow

1. `CreateBlockchainNeoForge` / `CreateBlockchainFabric` (platform entry points) are called by the loader.
2. NeoForge entry point force-loads `NeoForgeModFluidTypes`, `NeoForgeModFluids`, `NeoForgeModItems`, `NeoForgeModBlocks` (adds NeoForge entries to the common `DeferredRegister`s).
3. `CreateBlockchain.init()` calls `.register()` on every common `DeferredRegister`, registering all entries (both common and NeoForge-added).
4. NeoForge-only `DeferredRegister`s (`FLUID_TYPES`, `FLUIDS`, `LOOT_MODIFIER_SERIALIZERS`) are registered separately.

### Key Classes

| Class | Location | Purpose |
|-------|----------|---------|
| `CreateBlockchain` | `common/` | MODID constant + `init()` |
| `CurrencyMinerBlockEntity` | `common/block/entity/` | All mining logic, GeckoLib, goggle tooltip |
| `CurrencyMinerBlock` | `common/block/` | Block state, wrench support, player interaction |
| `CommonConfig` | `common/config/` | Supplier-based config values with defaults |
| `CurrencyTracker` | `common/world/` | `SavedData` tracking global coins mined |
| `IPlatformHelper` / `PlatformHelper` | `common/platform/` | ServiceLoader abstraction |
| `CreateBlockchainNeoForge` | `neoforge/` | `@Mod` entry, wires all NeoForge subsystems |
| `NeoForgeConfig` | `neoforge/config/` | `ModConfigSpec` + `bindToCommon()` |
| `CapabilityRegistry` | `neoforge/util/` | Energy / item / fluid capability registration |
| `NeoForgeModFluids` | `neoforge/fluid/` | Cryotheum Coolant `BaseFlowingFluid` |

### Dependencies

- **Create** (`tS7ygzAE`) — energy system, `IWrenchable`, `IHaveGoggleInformation`, mechanical crafting
- **Create: Numismatics** (`yU04m392`) — `Coin` enum, coin items
- **Create Additions** (`zBlHCLs2`) — NeoForge only; wires used in mechanical crafting recipe
- **GeckoLib** (`DTo3uxPN`) — block entity animations
- **Architectury API** `13.0.8` — cross-platform `DeferredRegister`, `RegistrySupplier`

Dependency Modrinth version IDs are in `gradle.properties`. Update Fabric-specific IDs there if dependency resolution fails for the Fabric submodule.
