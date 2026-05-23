package com.walkietalkie.mod;

import com.walkietalkie.mod.block.ModBlocks;
import com.walkietalkie.mod.blockentity.ModBlockEntities;
import com.walkietalkie.mod.item.ModItems;
import com.walkietalkie.mod.network.ModMessages;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(WalkieTalkie.MOD_ID)
public class WalkieTalkie {
    public static final String MOD_ID = "walkietalkie";
    public static final Logger LOGGER = LogManager.getLogger();

    public WalkieTalkie() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
    }
}
