package me.khajiitos.protectyourstructures;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ProtectYourStructures.MOD_ID)
public class ProtectYourStructures {
    public static final String MOD_ID = "protectyourstructures";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public ProtectYourStructures(IEventBus modEventBus) {
        Effects.init(modEventBus);
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(new EventListeners());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Create the config file immediately on startup if it doesn't exist yet.
        // This runs before any world loads, so the file is always present.
        Config.createIfMissing();
    }
}
