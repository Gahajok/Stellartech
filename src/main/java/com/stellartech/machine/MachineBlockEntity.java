package com.stellartech.machine;

import com.stellartech.ModRegistry;
import com.stellartech.SpaceEvents;
import com.stellartech.StellarTech;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/** Одна логика для всех машин; поведение задаёт MachineType. */
public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    private static final int PROCESS_TIME = 100;
    private static final int PROCESS_COST = 20;
    private static final int OXYGEN_COST = 30;
    private static final int OXYGEN_RADIUS = 8;
    private static final int MAX_NETWORK = 256;

    private final MachineType type;
    private final Buffer energy;
    private int progress;
    private int maxProgress = PROCESS_TIME;

    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && type.accepts(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energy.getEnergyStored() & 0xFFFF;
                case 1 -> energy.getEnergyStored() >>> 16;
                case 2 -> progress;
                default -> maxProgress;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return 4;
        }
    };

    private LazyOptional<IEnergyStorage> energyCap;
    private LazyOptional<IItemHandler> itemCap;

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.MACHINE_BE.get(), pos, state);
        this.type = ((MachineBlock) state.getBlock()).type;
        this.energy = new Buffer(type.capacity, type.producesEnergy() ? 0 : 1000, type.producesEnergy() ? 1000 : 0);
        createCaps();
    }

    private void createCaps() {
        energyCap = LazyOptional.of(() -> energy);
        itemCap = LazyOptional.of(() -> new Automation(items));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        switch (be.type.kind) {
            case GENERATOR -> be.tickGenerator();
            case SOLAR -> be.tickSolar(level, pos);
            case PROCESSOR -> be.tickProcessor();
            case OXYGEN -> be.tickOxygen(level, pos);
        }
        if (be.type.producesEnergy()) {
            be.pushEnergy(level);
        }
    }

    private void tickGenerator() {
        boolean full = energy.getEnergyStored() >= energy.getMaxEnergyStored();
        if (progress > 0) {
            if (!full) {
                energy.add(type.output());
                progress--;
                setChanged();
            }
            return;
        }
        ItemStack fuel = items.getStackInSlot(0);
        int burn = fuel.isEmpty() ? 0 : type.burnTime(fuel);
        if (burn > 0 && !full) {
            maxProgress = burn;
            progress = burn;
            if (fuel.hasCraftingRemainingItem()) {
                items.setStackInSlot(0, fuel.getCraftingRemainingItem());
            } else {
                items.extractItem(0, 1, false);
            }
            setChanged();
        }
    }

    private void tickSolar(Level level, BlockPos pos) {
        boolean moon = level.dimension() == StellarTech.MOON;
        boolean sunny = moon || (level.isDay() && !level.isRaining());
        if (sunny && level.canSeeSky(pos.above())) {
            energy.add(moon ? type.output() * 3 : type.output());
            setChanged();
        }
    }

    private void tickProcessor() {
        ItemStack result = type.result(items.getStackInSlot(0));
        if (result.isEmpty() || !fitsOutput(result)) {
            progress = 0;
            return;
        }
        if (energy.getEnergyStored() < PROCESS_COST) {
            return;
        }
        energy.use(PROCESS_COST);
        maxProgress = PROCESS_TIME;
        if (++progress >= PROCESS_TIME) {
            progress = 0;
            items.extractItem(0, 1, false);
            ItemStack out = items.getStackInSlot(1);
            if (out.isEmpty()) {
                items.setStackInSlot(1, result);
            } else {
                ItemStack grown = out.copy();
                grown.grow(result.getCount());
                items.setStackInSlot(1, grown);
            }
        }
        setChanged();
    }

    private boolean fitsOutput(ItemStack result) {
        ItemStack out = items.getStackInSlot(1);
        return out.isEmpty() || (ItemStack.isSameItemSameTags(out, result)
                && out.getCount() + result.getCount() <= out.getMaxStackSize());
    }

    private void tickOxygen(Level level, BlockPos pos) {
        if (energy.getEnergyStored() < OXYGEN_COST) {
            return;
        }
        energy.use(OXYGEN_COST);
        setChanged();
        if (level.getGameTime() % 10 == 0) {
            for (Player player : level.getEntitiesOfClass(Player.class, new AABB(pos).inflate(OXYGEN_RADIUS))) {
                player.getPersistentData().putLong(SpaceEvents.OXYGEN_UNTIL, level.getGameTime() + 40);
            }
        }
    }

    /** Ищет потребителей напрямую и по кабелям и раздаёт им энергию. */
    private void pushEnergy(Level level) {
        int budget = Math.min(energy.getEnergyStored(), 1000);
        if (budget <= 0) {
            return;
        }
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        List<IEnergyStorage> receivers = new ArrayList<>();
        visited.add(worldPosition);
        queue.add(worldPosition);
        while (!queue.isEmpty() && visited.size() < MAX_NETWORK) {
            BlockPos current = queue.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = current.relative(direction);
                if (!level.isLoaded(next) || !visited.add(next)) {
                    continue;
                }
                if (level.getBlockState(next).getBlock() instanceof CableBlock) {
                    queue.add(next);
                    continue;
                }
                BlockEntity other = level.getBlockEntity(next);
                if (other != null) {
                    other.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite())
                            .filter(IEnergyStorage::canReceive)
                            .ifPresent(receivers::add);
                }
            }
        }
        for (IEnergyStorage receiver : receivers) {
            int accepted = receiver.receiveEnergy(budget, false);
            if (accepted > 0) {
                energy.use(accepted);
                budget -= accepted;
                setChanged();
            }
            if (budget <= 0) {
                break;
            }
        }
    }

    public void dropContents() {
        for (int i = 0; i < items.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    items.getStackInSlot(i));
        }
    }

    public ItemStackHandler getItems() {
        return items;
    }

    public MachineType getMachineType() {
        return type;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(id, inventory, this, data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", items.serializeNBT());
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("progress", progress);
        tag.putInt("maxProgress", maxProgress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("items"));
        energy.set(tag.getInt("energy"));
        progress = tag.getInt("progress");
        maxProgress = tag.getInt("maxProgress");
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            return energyCap.cast();
        }
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return itemCap.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCap.invalidate();
        itemCap.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        createCaps();
    }

    private static class Buffer extends EnergyStorage {
        Buffer(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }

        void add(int amount) {
            energy = Math.min(capacity, energy + amount);
        }

        void use(int amount) {
            energy = Math.max(0, energy - amount);
        }

        void set(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }

    /** Для воронок: класть только во вход, забирать только из выхода. */
    private record Automation(ItemStackHandler items) implements IItemHandler {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return items.isItemValid(slot, stack);
        }
    }
}
