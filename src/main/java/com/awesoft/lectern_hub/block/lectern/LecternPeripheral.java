package com.awesoft.lectern_hub.block.lectern;


import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.shared.Capabilities;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerComputerRegistry;
import dan200.computercraft.shared.computer.core.ServerContext;
import dan200.computercraft.shared.lectern.CustomLecternBlockEntity;
import dan200.computercraft.shared.peripheral.modem.wired.WiredModemFullBlockEntity;
import dan200.computercraft.shared.pocket.core.PocketHolder;
import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class LecternPeripheral implements IPeripheral {
    private int invalidSides = 0;
    private final CustomLecternBlockEntity blkEntity;

    public LecternPeripheral(CustomLecternBlockEntity blkEntity) {
        this.blkEntity = blkEntity;
    }

    @Override
    public String getType() {
        return "cc_lectern";
    }

    @Override
    public boolean equals(@Nullable IPeripheral iPeripheral) {
        return this == iPeripheral;
    }

    @javax.annotation.Nullable
    public static UUID getInstanceID(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.hasUUID("InstanceId") ? nbt.getUUID("InstanceId") : null;
    }

    private static int getSessionID(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.contains("SessionId") ? nbt.getInt("SessionId") : -1;
    }

    @javax.annotation.Nullable
    public static ServerComputer getServerComputer(ServerComputerRegistry registry, ItemStack stack) {
        return (ServerComputer)registry.get(getSessionID(stack), getInstanceID(stack));
    }

    @javax.annotation.Nullable
    public static ServerComputer getServerComputer(MinecraftServer server, ItemStack stack) {
        return getServerComputer(ServerContext.get(server).registry(), stack);
    }

    @Override
    public void attach(@Nonnull IComputerAccess computer) {
        IPeripheral.super.attach(computer);
    }

    @Override
    public void detach(@Nonnull IComputerAccess computer) {
        IPeripheral.super.detach(computer);
    }

    public ItemStack getPocket() {
        if (blkEntity.getLevel() == null || blkEntity.getLevel().isClientSide) return null;

        ItemStack item = blkEntity.getItem();
        if (!(item.getItem() instanceof PocketComputerItem pocketItem)) return null;
        return item;
    }

    public ServerComputer getPocketComputer(ItemStack item) {
        var serverComp = getServerComputer(blkEntity.getLevel().getServer(), item);
        return serverComp;
    }

    public boolean isValid() {
        return blkEntity.getItem().getItem() instanceof PocketComputerItem;
    }

    @LuaFunction
    public final void turnOn() {
        if (!isValid()) return;
        ServerComputer computer = getPocketComputer(getPocket());
        if (computer != null) {
            computer.turnOn();
        }

    }

    @LuaFunction
    public final void shutdown() {
        if (!isValid()) return;
        ServerComputer computer = getPocketComputer(getPocket());
        if (computer != null) computer.shutdown();


    }

    @LuaFunction
    public final void reboot() {
        if (!isValid()) return;
        ServerComputer computer = getPocketComputer(getPocket());
        if (computer != null) computer.reboot();

    }

    @LuaFunction
    public final int getID() {
        if (!isValid()) return -1;
        ServerComputer computer = getPocketComputer(getPocket());
        return computer.getID();
    }

    @LuaFunction
    public final boolean isOn() {
        if (!isValid()) return false;
        ServerComputer computer = getPocketComputer(getPocket());
        return computer != null && computer.isOn();
    }

    @javax.annotation.Nullable
    @LuaFunction
    public final String getLabel() {
        if (!isValid()) return null;
        ServerComputer computer = getPocketComputer(getPocket());
        return computer.getLabel();
    }

    @LuaFunction
    public final boolean isPocket() {
        return isValid();
    }

    /* deprecated code
    @LuaFunction(mainThread = true)
    public final void attachPC() {
        if (blkEntity.getLevel() == null || blkEntity.getLevel().isClientSide) return;

        ItemStack item = blkEntity.getItem();
        if (!(item.getItem() instanceof PocketComputerItem pocketItem)) return;

        var holder = new PocketHolder.LecternHolder(blkEntity);
        var serverComp = getServerComputer(blkEntity.getLevel().getServer(), item);
        if (serverComp == null) return;

        var periphBlk = blkEntity.getLevel().getExistingBlockEntity(blkEntity.getBlockPos().offset(0,-1,0));

        if (periphBlk == null) return;
        if (periphBlk instanceof WiredModemFullBlockEntity modemFullBlock) {
            periphBlk.getCapability(Capabilities.CAPABILITY_PERIPHERAL, Direction.DOWN).ifPresent(iPeripheral -> {
                serverComp.setPeripheral(ComputerSide.BOTTOM,iPeripheral);

            });
        }

    }

    @LuaFunction
    public final void detachPC() {
        if (blkEntity.getLevel() == null || blkEntity.getLevel().isClientSide) return;

        ItemStack item = blkEntity.getItem();
        if (!(item.getItem() instanceof PocketComputerItem pocketItem)) return;

        var holder = new PocketHolder.LecternHolder(blkEntity);
        var serverComp = getServerComputer(blkEntity.getLevel().getServer(), item);
        if (serverComp == null) return;

        var periphBlk = blkEntity.getLevel().getExistingBlockEntity(blkEntity.getBlockPos().offset(0,-1,0));

        if (periphBlk == null) return;
        if (periphBlk instanceof WiredModemFullBlockEntity modemFullBlock) {
            periphBlk.getCapability(Capabilities.CAPABILITY_PERIPHERAL, Direction.DOWN).ifPresent(iPeripheral -> {
                serverComp.setPeripheral(ComputerSide.BOTTOM,null);
            });
        }

    }

    @LuaFunction
    public final boolean isAttached() {
        if (blkEntity.getLevel() == null || blkEntity.getLevel().isClientSide) return false;

        ItemStack item = blkEntity.getItem();
        if (!(item.getItem() instanceof PocketComputerItem pocketItem)) return false;

        var holder = new PocketHolder.LecternHolder(blkEntity);
        var serverComp = getServerComputer(blkEntity.getLevel().getServer(), item);
        if (serverComp == null) return false;

        var periphBlk = blkEntity.getLevel().getExistingBlockEntity(blkEntity.getBlockPos().offset(0,-1,0));

        AtomicBoolean isAttached = new AtomicBoolean(false);

        if (periphBlk == null) return false;
        if (periphBlk instanceof WiredModemFullBlockEntity modemFullBlock) {
            periphBlk.getCapability(Capabilities.CAPABILITY_PERIPHERAL, Direction.DOWN).ifPresent(iPeripheral -> {
                isAttached.set(serverComp.getPeripheral(ComputerSide.BOTTOM) == iPeripheral);
            });
        }

        return isAttached.get();
    }*/
}
