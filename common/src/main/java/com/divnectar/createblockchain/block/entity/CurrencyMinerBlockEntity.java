package com.divnectar.createblockchain.block.entity;

import com.divnectar.createblockchain.CreateBlockchain;
import com.divnectar.createblockchain.block.CurrencyMinerBlock;
import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.config.CommonConfig;
import com.divnectar.createblockchain.item.ModItems;
import com.divnectar.createblockchain.platform.PlatformHelper;
import com.divnectar.createblockchain.sound.ModSounds;
import com.divnectar.createblockchain.world.CurrencyTracker;
import com.mojang.logging.LogUtils;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import dev.ithundxr.createnumismatics.content.backend.Coin;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

public class CurrencyMinerBlockEntity extends BlockEntity implements GeoBlockEntity, IHaveGoggleInformation {

    private static final Logger LOGGER = LogUtils.getLogger();
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    protected static final RawAnimation ACTIVE_ANIM = RawAnimation.begin().thenLoop("animation.Currency MinerGGL.transition");
    protected static final RawAnimation IDLE_ANIM   = RawAnimation.begin().thenLoop("idle");

    // --- Raw storage (no NeoForge capability types) ---
    private int storedEnergy = 0;
    // slot 0 = coin output, slot 1 = mining core
    private final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    private Fluid coolantFluid = Fluids.EMPTY;
    private int coolantAmount = 0;

    // --- Mining state ---
    private long energyToMine;
    private long accumulatedEnergy = 0;
    private int lastEnergyConsumed = 0;
    private int heat = 0;
    private boolean isCoolingDown = false;
    private static final int MAX_HEAT = 100;

    public CurrencyMinerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.CURRENCY_MINER_BE.get(), pos, state);
        this.energyToMine = CommonConfig.BASE_ENERGY_PER_COIN.getAsInt();
    }

    // -------------------------------------------------------------------------
    // Energy accessors (used by NeoForge capability wrappers in neoforge/)
    // -------------------------------------------------------------------------

    public int getStoredEnergy()  { return storedEnergy; }
    public int getMaxEnergy()     { return CommonConfig.ENERGY_CAPACITY.getAsInt(); }
    public int getMaxTransfer()   { return CommonConfig.MAX_ENERGY_CONSUMPTION.getAsInt(); }

    /** Called by NeoForge energy capability to push FE into the block. */
    public int receiveEnergy(int maxReceive, boolean simulate) {
        int capacity = CommonConfig.ENERGY_CAPACITY.getAsInt();
        int space = capacity - storedEnergy;
        int maxTransfer = CommonConfig.MAX_ENERGY_CONSUMPTION.getAsInt();
        int received = Math.min(maxReceive, Math.min(space, maxTransfer));
        if (!simulate && received > 0) {
            storedEnergy += received;
            setChanged();
        }
        return received;
    }

    // -------------------------------------------------------------------------
    // Item accessors (used by NeoForge item-handler capability wrappers)
    // -------------------------------------------------------------------------

    public ItemStack getStackInSlot(int slot) {
        return (slot >= 0 && slot < items.size()) ? items.get(slot) : ItemStack.EMPTY;
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot >= 0 && slot < items.size()) {
            items.set(slot, stack);
            setChanged();
        }
    }

    /** Insert into a slot; returns the remainder. */
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < 0 || slot >= items.size() || stack.isEmpty()) return stack;
        ItemStack current = items.get(slot);
        int limit = (slot == 0) ? 64 : 1;
        if (!current.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(current, stack)) return stack;
            limit = Math.min(limit, stack.getMaxStackSize()) - current.getCount();
        }
        if (limit <= 0) return stack;
        int toInsert = Math.min(stack.getCount(), limit);
        if (!simulate) {
            if (current.isEmpty()) {
                items.set(slot, stack.copyWithCount(toInsert));
            } else {
                current.grow(toInsert);
            }
            setChanged();
        }
        if (toInsert >= stack.getCount()) return ItemStack.EMPTY;
        return stack.copyWithCount(stack.getCount() - toInsert);
    }

    /** Extract from a slot; returns the extracted stack. */
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < 0 || slot >= items.size()) return ItemStack.EMPTY;
        ItemStack current = items.get(slot);
        if (current.isEmpty()) return ItemStack.EMPTY;
        int extracted = Math.min(amount, current.getCount());
        ItemStack result = current.copyWithCount(extracted);
        if (!simulate) {
            current.shrink(extracted);
            if (current.isEmpty()) items.set(slot, ItemStack.EMPTY);
            setChanged();
        }
        return result;
    }

    public ItemStack removeCoreForPlayer() {
        return extractItem(1, 1, false);
    }

    // -------------------------------------------------------------------------
    // Fluid accessors (used by NeoForge fluid-handler capability wrapper)
    // -------------------------------------------------------------------------

    public Fluid getCoolantFluid()  { return coolantFluid; }
    public int getCoolantAmount()   { return coolantAmount; }

    public void setCoolant(Fluid fluid, int amount) {
        this.coolantFluid  = (amount <= 0) ? Fluids.EMPTY : fluid;
        this.coolantAmount = Math.max(0, Math.min(amount, CommonConfig.MAX_COOLANT_MB));
        setChanged();
    }

    // -------------------------------------------------------------------------
    // Tick
    // -------------------------------------------------------------------------

    public static void tick(Level level, BlockPos pos, BlockState state, CurrencyMinerBlockEntity be) {
        if (level.isClientSide) return;

        be.updateMiningCost();

        ItemStack coreStack = be.items.get(1);
        boolean isBroken = coreStack.isEmpty() || coreStack.getDamageValue() >= coreStack.getMaxDamage();

        // Overheat state machine
        if (be.isCoolingDown) {
            if (be.heat <= CommonConfig.COOLDOWN_THRESHOLD.getAsInt()) {
                be.isCoolingDown = false;
            }
        } else if (be.heat >= CommonConfig.OVERHEAT_THRESHOLD.getAsInt()) {
            be.isCoolingDown = true;
        }

        int energyConsumed = 0;
        boolean isWorking = false;

        if (!isBroken && !be.isCoolingDown) {
            int maxConsume = CommonConfig.MAX_ENERGY_CONSUMPTION.getAsInt();
            int available = Math.min(maxConsume, be.storedEnergy);
            if (available > 0) {
                isWorking = true;
                energyConsumed = available;
                be.storedEnergy -= energyConsumed;
                be.accumulatedEnergy += be.getEnergyWithHeatModifier(energyConsumed);
                be.heat = Math.min(MAX_HEAT, be.heat + CommonConfig.HEAT_GENERATION_RATE.getAsInt());
            }
        }

        be.handleCooling();

        // Update POWERED block state
        if (state.getValue(CurrencyMinerBlock.POWERED) != isWorking) {
            level.setBlock(pos, state.setValue(CurrencyMinerBlock.POWERED, isWorking), 3);
        }

        // Produce coins
        if (be.accumulatedEnergy >= be.energyToMine) {
            int coinsToMine = (int) (be.accumulatedEnergy / be.energyToMine);
            for (int i = 0; i < coinsToMine; i++) be.mineCoin();
            be.accumulatedEnergy %= be.energyToMine;
        }

        // Sync client when energy consumption changes or every second
        if (be.lastEnergyConsumed != energyConsumed || level.getGameTime() % 20 == 0) {
            be.lastEnergyConsumed = energyConsumed;
            setChanged(level, pos, state);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        }
    }

    private void handleCooling() {
        if (this.heat > 0) {
            int coolingPower = CommonConfig.PASSIVE_COOLING_RATE.getAsInt();
            if (this.coolantAmount > 0) {
                Fluid fluid = this.coolantFluid;
                if (fluid == Fluids.WATER || PlatformHelper.get().isCryotheumFluid(fluid)) {
                    coolingPower += CommonConfig.ACTIVE_COOLING_RATE.getAsInt();
                    this.coolantAmount = Math.max(0, this.coolantAmount - 1);
                    if (this.coolantAmount == 0) this.coolantFluid = Fluids.EMPTY;
                }
            }
            this.heat = Math.max(0, this.heat - coolingPower);
        }
    }

    private int getEnergyWithHeatModifier(int energyIn) {
        return (this.heat > 75) ? energyIn / 2 : energyIn;
    }

    private void mineCoin() {
        if (!(this.level instanceof ServerLevel serverLevel)) return;

        ItemStack coreStack = this.items.get(1);
        if (coreStack.isEmpty() || !coreStack.is(ModItems.MINING_CORE.get())) return;

        CurrencyTracker.get(serverLevel).incrementMined();

        int damage = CommonConfig.DURABILITY_DAMAGE_STANDARD.getAsInt();
        if (this.coolantAmount > 0 && this.coolantFluid == Fluids.WATER) {
            damage = CommonConfig.DURABILITY_DAMAGE_WATER.getAsInt();
        }

        coreStack.hurtAndBreak(damage, serverLevel, null, (item) ->
                this.items.set(1, ItemStack.EMPTY));

        String coinTypeName = CommonConfig.COIN_TO_GENERATE.get().toUpperCase();
        Coin coinToMine;
        try {
            coinToMine = Coin.valueOf(coinTypeName);
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Invalid coin type '{}' in config. Defaulting to BEVEL.", coinTypeName);
            coinToMine = Coin.BEVEL;
        }

        ItemStack coinStack = new ItemStack(coinToMine.asStack().getItem());
        insertItem(0, coinStack, false);
        serverLevel.playSound(null, this.worldPosition, ModSounds.COIN_CHACHING.get(), SoundSource.BLOCKS, 0.5f, 1.5f);
    }

    private void updateMiningCost() {
        if (!(this.level instanceof ServerLevel serverLevel)) return;
        int totalMined = CurrencyTracker.get(serverLevel).getTotalMined();
        long bonus = (long) Math.floor((double) totalMined / CommonConfig.DIFFICULTY_INTERVAL.getAsInt())
                * CommonConfig.DIFFICULTY_BONUS.getAsInt();
        long newCost = CommonConfig.BASE_ENERGY_PER_COIN.getAsInt() + bonus;
        if (this.energyToMine != newCost) {
            this.energyToMine = newCost;
            setChanged(level, this.worldPosition, this.getBlockState());
            level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    // -------------------------------------------------------------------------
    // GeckoLib
    // -------------------------------------------------------------------------

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    private PlayState predicate(AnimationState<CurrencyMinerBlockEntity> state) {
        if (state.getAnimatable().getBlockState().getValue(CurrencyMinerBlock.POWERED)) {
            return state.setAndContinue(ACTIVE_ANIM);
        }
        return state.setAndContinue(IDLE_ANIM);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return this.cache; }

    // -------------------------------------------------------------------------
    // Data sync
    // -------------------------------------------------------------------------

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, provider);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider) {
        loadAdditional(tag, provider);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider provider) {
        super.onDataPacket(net, pkt, provider);
    }

    // -------------------------------------------------------------------------
    // NBT
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("storedEnergy", this.storedEnergy);
        tag.putLong("accumulatedEnergy", this.accumulatedEnergy);
        tag.putInt("lastEnergyConsumed", this.lastEnergyConsumed);
        tag.putLong("energyToMine", this.energyToMine);
        tag.putInt("heat", this.heat);
        tag.putBoolean("isCoolingDown", this.isCoolingDown);
        // Items
        ContainerHelper.saveAllItems(tag, this.items, provider);
        // Fluid
        if (!this.coolantFluid.isSame(Fluids.EMPTY) && this.coolantAmount > 0) {
            ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(this.coolantFluid);
            if (fluidId != null) {
                tag.putString("coolantFluid", fluidId.toString());
                tag.putInt("coolantAmount", this.coolantAmount);
            }
        }
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.storedEnergy       = tag.getInt("storedEnergy");
        this.accumulatedEnergy  = tag.getLong("accumulatedEnergy");
        this.lastEnergyConsumed = tag.getInt("lastEnergyConsumed");
        this.energyToMine       = tag.getLong("energyToMine");
        this.heat               = tag.getInt("heat");
        this.isCoolingDown      = tag.getBoolean("isCoolingDown");
        // Items
        ContainerHelper.loadAllItems(tag, this.items, provider);
        // Fluid
        if (tag.contains("coolantFluid")) {
            ResourceLocation fluidId = ResourceLocation.parse(tag.getString("coolantFluid"));
            Fluid fluid = BuiltInRegistries.FLUID.get(fluidId);
            this.coolantFluid  = (fluid != null) ? fluid : Fluids.EMPTY;
            this.coolantAmount = tag.getInt("coolantAmount");
        } else {
            this.coolantFluid  = Fluids.EMPTY;
            this.coolantAmount = 0;
        }
    }

    // -------------------------------------------------------------------------
    // Goggle tooltip (Create API — available on both platforms)
    // -------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String modId = CreateBlockchain.MODID;
        tooltip.add(Component.translatable("goggle." + modId + ".info.header"));

        ItemStack coreStack = this.items.get(1);
        if (coreStack.isEmpty()) {
            tooltip.add(Component.literal("  ").append(
                    Component.translatable("goggle." + modId + ".info.no_core")
                             .withStyle(ChatFormatting.RED)));
        } else {
            int current = coreStack.getMaxDamage() - coreStack.getDamageValue();
            int max     = coreStack.getMaxDamage();
            tooltip.add(Component.literal("  ")
                    .append(Component.translatable("goggle." + modId + ".info.durability"))
                    .append(Component.literal(": " + current + " / " + max)
                            .withStyle(current < max * 0.1 ? ChatFormatting.YELLOW : ChatFormatting.WHITE)));
        }

        if (this.isCoolingDown) {
            tooltip.add(Component.literal("  ").append(
                    Component.translatable("goggle." + modId + ".info.overheated")
                             .withStyle(ChatFormatting.RED)));
        } else {
            tooltip.add(Component.literal("  ")
                    .append(Component.translatable("goggle." + modId + ".info.heat"))
                    .append(Component.literal(": " + this.heat + "%")
                            .withStyle(this.heat > 75 ? ChatFormatting.YELLOW : ChatFormatting.WHITE)));
        }

        String coolantName = this.coolantFluid.isSame(Fluids.EMPTY) ? "None"
                : BuiltInRegistries.FLUID.getKey(this.coolantFluid).getPath();
        tooltip.add(Component.literal("  ")
                .append(Component.translatable("goggle." + modId + ".info.coolant"))
                .append(Component.literal(": " + this.coolantAmount + "mb " + coolantName)
                        .withStyle(ChatFormatting.AQUA)));

        tooltip.add(Component.literal("  ")
                .append(Component.translatable("goggle." + modId + ".info.usage"))
                .append(Component.literal(": " + this.lastEnergyConsumed + " FE/t")
                        .withStyle(ChatFormatting.AQUA)));

        double coinsPerMinute = 0;
        if (this.lastEnergyConsumed > 0 && !this.isCoolingDown) {
            double ticksPerCoin = (double) this.energyToMine
                    / getEnergyWithHeatModifier(this.lastEnergyConsumed);
            coinsPerMinute = 1200.0 / ticksPerCoin;
        }
        tooltip.add(Component.literal("  ")
                .append(Component.translatable("goggle." + modId + ".info.rate"))
                .append(Component.literal(String.format(": %.2f Coins/min", coinsPerMinute))
                        .withStyle(ChatFormatting.GREEN)));

        tooltip.add(Component.literal("  ")
                .append(Component.translatable("goggle." + modId + ".info.cost"))
                .append(Component.literal(": " + this.energyToMine + " FE")
                        .withStyle(ChatFormatting.GOLD)));

        ItemStack stored = this.items.get(0);
        tooltip.add(Component.literal("  ")
                .append(Component.translatable("goggle." + modId + ".info.stored"))
                .append(Component.literal(": " + stored.getCount() + " ")
                        .append(stored.getHoverName())
                        .withStyle(ChatFormatting.WHITE)));

        return true;
    }
}
