package com.awesoft.lectern_hub.block.lectern;

import com.awesoft.lectern_hub.LecternHub;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.shared.lectern.CustomLecternBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = LecternHub.MODID)
public class LecternPeripheralProvider {
    private static final ResourceLocation ID = new ResourceLocation(LecternHub.MODID, "pocket_computer");

    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject() instanceof CustomLecternBlockEntity lectern) {
            // Wrap our peripheral in a capability provider
            var peripheral = new LecternPeripheral(lectern);
            event.addCapability(ID, new ICapabilityProvider() {
                private final LazyOptional<IPeripheral> lazy = LazyOptional.of(() -> peripheral);

                @NotNull
                @Override
                public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
                    if (cap == dan200.computercraft.shared.Capabilities.CAPABILITY_PERIPHERAL) {
                        return lazy.cast();
                    }
                    return LazyOptional.empty();
                }
            });
        }
    }
}
