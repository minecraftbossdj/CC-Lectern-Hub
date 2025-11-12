package com.awesoft.lectern_hub;


import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


@Mod("lectern_hub")
public class LecternHub {

    public static final String NAME = "Lectern Hub";
    public static final Logger LOGGER = LogManager.getLogger(NAME);
    public static final String MODID = "lectern_hub";

    public LecternHub() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        MinecraftForge.EVENT_BUS.register(this);

    }

}
