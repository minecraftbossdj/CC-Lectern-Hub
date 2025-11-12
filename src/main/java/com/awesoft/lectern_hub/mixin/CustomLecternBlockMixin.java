package com.awesoft.lectern_hub.mixin;

import dan200.computercraft.core.computer.ComputerSide;
import dan200.computercraft.shared.Capabilities;
import dan200.computercraft.shared.ModRegistry;
import dan200.computercraft.shared.computer.core.ServerComputer;
import dan200.computercraft.shared.computer.core.ServerComputerRegistry;
import dan200.computercraft.shared.computer.core.ServerContext;
import dan200.computercraft.shared.lectern.CustomLecternBlock;
import dan200.computercraft.shared.lectern.CustomLecternBlockEntity;
import dan200.computercraft.shared.peripheral.modem.wired.WiredModemFullBlockEntity;
import dan200.computercraft.shared.pocket.items.PocketComputerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin (CustomLecternBlock.class)
public class CustomLecternBlockMixin {

    @Unique
    @javax.annotation.Nullable
    private static UUID getInstanceID(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.hasUUID("InstanceId") ? nbt.getUUID("InstanceId") : null;
    }

    @Unique
    private static int getSessionID(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null && nbt.contains("SessionId") ? nbt.getInt("SessionId") : -1;
    }

    @Unique
    @javax.annotation.Nullable
    private static ServerComputer getServerComputer(ServerComputerRegistry registry, ItemStack stack) {
        return (ServerComputer)registry.get(getSessionID(stack), getInstanceID(stack));
    }

    @Unique
    @javax.annotation.Nullable
    private static ServerComputer getServerComputer(MinecraftServer server, ItemStack stack) {
        return getServerComputer(ServerContext.get(server).registry(), stack);
    }

    @Inject(
            method = "replaceLectern",
            at = @At("HEAD")
    )
    private static void replaceLectern(Level level, BlockPos pos, BlockState blockState, ItemStack item, CallbackInfo ci) {
        if (level.isClientSide) return;
        if (item.getItem() instanceof PocketComputerItem pocket) {
            var serverComp = getServerComputer(level.getServer(), item);
            var periphBlk = level.getExistingBlockEntity(pos.offset(0,-1,0));

            if (periphBlk == null || serverComp == null) return;
            if (periphBlk instanceof WiredModemFullBlockEntity modemFullBlock) {
                periphBlk.getCapability(Capabilities.CAPABILITY_PERIPHERAL, Direction.DOWN).ifPresent(iPeripheral -> {
                    serverComp.setPeripheral(ComputerSide.BOTTOM, iPeripheral);
                });
            }
        }
    }


    @Inject(
            method = "dropItem",
            at = @At("HEAD")
    )
    private static void dropItem(Level level, BlockPos pos, BlockState state, ItemStack stack, CallbackInfo ci) {
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof PocketComputerItem) {
                ServerComputer serverComp = getServerComputer(level.getServer(),stack);
                serverComp.setPeripheral(ComputerSide.BOTTOM, null);
            }
        }
    }

    /*

    @Inject(
            method = "itemChanged",
            at = @At("TAIL")
    )
    private void itemChanged(CallbackInfo ci) {
        CustomLecternBlockEntity lectern = (CustomLecternBlockEntity) (Object) this;

        if (lectern.getLevel().isClientSide) return;
        if (this.item.getItem() instanceof PocketComputerItem pocket) {
            var serverComp = getServerComputer(lectern.getLevel().getServer(), this.item);
            var periphBlk = lectern.getLevel().getExistingBlockEntity(lectern.getBlockPos().offset(0,-1,0));

            if (periphBlk == null || serverComp == null) return;
            if (periphBlk instanceof WiredModemFullBlockEntity modemFullBlock) {
                periphBlk.getCapability(Capabilities.CAPABILITY_PERIPHERAL, Direction.DOWN).ifPresent(iPeripheral -> {
                    serverComp.setPeripheral(ComputerSide.BOTTOM,iPeripheral);
                });
            }
        }
    }


    @Inject(
            method = "setItem",
            at = @At("HEAD")
    )
    void setItem(ItemStack toItem, CallbackInfo ci) {
        System.out.println(toItem);
        if (toItem.isEmpty()) {
            System.out.println("NO MORE FORTNITE");

            CustomLecternBlockEntity lectern = (CustomLecternBlockEntity) (Object) this;

            if (lectern.getLevel().isClientSide) return;
            if (this.item.getItem() instanceof PocketComputerItem pocket) {
                var serverComp = getServerComputer(lectern.getLevel().getServer(), this.item);

                serverComp.setPeripheral(ComputerSide.BOTTOM,null);
            }
        }
    }*/

}
