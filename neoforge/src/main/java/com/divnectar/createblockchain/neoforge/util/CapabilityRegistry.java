package com.divnectar.createblockchain.neoforge.util;

import com.divnectar.createblockchain.block.CurrencyMinerBlock;
import com.divnectar.createblockchain.block.ModBlocks;
import com.divnectar.createblockchain.block.entity.CurrencyMinerBlockEntity;
import com.divnectar.createblockchain.config.CommonConfig;
import com.divnectar.createblockchain.item.ModItems;
import com.divnectar.createblockchain.neoforge.fluid.NeoForgeModFluids;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;

public class CapabilityRegistry {

    @SubscribeEvent
    public void registerCapabilities(RegisterCapabilitiesEvent event) {

        // --- Energy (sides perpendicular to facing) ---
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlocks.CURRENCY_MINER_BE.get(),
                (be, side) -> {
                    Direction facing = be.getBlockState().getValue(CurrencyMinerBlock.FACING);
                    if (side == facing.getClockWise() || side == facing.getCounterClockWise()) {
                        return new IEnergyStorage() {
                            @Override public int receiveEnergy(int maxReceive, boolean simulate) {
                                return be.receiveEnergy(maxReceive, simulate);
                            }
                            @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
                            @Override public int getEnergyStored()  { return be.getStoredEnergy(); }
                            @Override public int getMaxEnergyStored() { return be.getMaxEnergy(); }
                            @Override public boolean canExtract() { return false; }
                            @Override public boolean canReceive() { return true; }
                        };
                    }
                    return null;
                }
        );

        // --- Items ---
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlocks.CURRENCY_MINER_BE.get(),
                (be, side) -> {
                    Direction facing = be.getBlockState().getValue(CurrencyMinerBlock.FACING);
                    // Back face → extract coins (slot 0)
                    if (side == facing.getOpposite()) {
                        return new IItemHandler() {
                            @Override public int getSlots() { return 1; }
                            @Override public @NotNull ItemStack getStackInSlot(int slot) {
                                return slot == 0 ? be.getStackInSlot(0) : ItemStack.EMPTY;
                            }
                            @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                                return stack;
                            }
                            @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                                return slot == 0 ? be.extractItem(0, amount, simulate) : ItemStack.EMPTY;
                            }
                            @Override public int getSlotLimit(int slot) { return 64; }
                            @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return false; }
                        };
                    }
                    // Front face → insert mining core (slot 1)
                    if (side == facing) {
                        return new IItemHandler() {
                            @Override public int getSlots() { return 1; }
                            @Override public @NotNull ItemStack getStackInSlot(int slot) {
                                return slot == 0 ? be.getStackInSlot(1) : ItemStack.EMPTY;
                            }
                            @Override public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                                return slot == 0 ? be.insertItem(1, stack, simulate) : stack;
                            }
                            @Override public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                                return ItemStack.EMPTY;
                            }
                            @Override public int getSlotLimit(int slot) { return 1; }
                            @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                                return stack.is(ModItems.MINING_CORE.get());
                            }
                        };
                    }
                    return null;
                }
        );

        // --- Fluid (top face only) ---
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlocks.CURRENCY_MINER_BE.get(),
                (be, side) -> {
                    if (side == Direction.UP) {
                        return new IFluidHandler() {
                            @Override public int getTanks() { return 1; }

                            @Override public @NotNull FluidStack getFluidInTank(int tank) {
                                if (tank == 0 && be.getCoolantAmount() > 0) {
                                    return new FluidStack(be.getCoolantFluid(), be.getCoolantAmount());
                                }
                                return FluidStack.EMPTY;
                            }

                            @Override public int getTankCapacity(int tank) {
                                return CommonConfig.MAX_COOLANT_MB;
                            }

                            @Override public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
                                return stack.getFluid() == Fluids.WATER
                                        || (NeoForgeModFluids.SOURCE_CRYOTHEUM_COOLANT.isPresent()
                                            && stack.getFluid() == NeoForgeModFluids.SOURCE_CRYOTHEUM_COOLANT.get());
                            }

                            @Override public int fill(FluidStack resource, FluidAction action) {
                                if (resource.isEmpty() || !isFluidValid(0, resource)) return 0;
                                if (be.getCoolantAmount() > 0
                                        && !be.getCoolantFluid().isSame(resource.getFluid())) return 0;
                                int space = CommonConfig.MAX_COOLANT_MB - be.getCoolantAmount();
                                int filled = Math.min(resource.getAmount(), space);
                                if (action.execute() && filled > 0) {
                                    be.setCoolant(resource.getFluid(), be.getCoolantAmount() + filled);
                                }
                                return filled;
                            }

                            @Override public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
                                return FluidStack.EMPTY; // no draining
                            }

                            @Override public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
                                return FluidStack.EMPTY; // no draining
                            }
                        };
                    }
                    return null;
                }
        );
    }
}
