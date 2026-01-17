package org.eu.hanana.reimu.mc.updater;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import lombok.Getter;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.eu.hanana.reimu.mc.updater.command.CheckCommand;
import org.eu.hanana.reimu.mc.updater.command.GetCommand;
import org.eu.hanana.reimu.mc.updater.config_tasks.GetClientModListTask;
import org.eu.hanana.reimu.mc.updater.core.NeoChecker;
import org.eu.hanana.reimu.mc.updater.core.NeoForgeModInfoProvider;
import org.eu.hanana.reimu.mc.updater.network.ModListPacket;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(NeoModUpdater.MODID)
public class NeoModUpdater {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "neomodupdater";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public NeoModUpdater(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::preInit);
        modEventBus.addListener(this::registerPayloadHandlers);
        modEventBus.addListener(this::registerConfigurationTasks);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (NeoModUpdater) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);


        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
    public void registerPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        // Sets the current network version
        final PayloadRegistrar registrar = event.registrar("1").executesOn(HandlerThread.NETWORK);
        registrar.optional().configurationBidirectional(ModListPacket.TYPE,ModListPacket.STREAM_CODEC,new ModListPacket.Handler());
    }
    public void registerConfigurationTasks(final RegisterConfigurationTasksEvent event) {
        event.register(new GetClientModListTask(event.getListener()));
    }
    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

    }
    @Getter
    private static boolean isChecking = false;
    public static NeoChecker neoforgeCheckUpdate(){

        var nc = new NeoChecker(new NeoForgeModInfoProvider(){
            @Override
            public void onStartChacking() {
                super.onStartChacking();
                isChecking=true;
            }

            @Override
            public void onCheckFinished(NeoChecker neoChecker) {
                super.onCheckFinished(neoChecker);
                isChecking=false;
                LOGGER.info("Update check finished");
            }
        },NeoChecker.LATEST);
        nc.startAsyncCheck();
        return nc;
    }
    public void preInit(FMLCommonSetupEvent evt) {
        neoforgeCheckUpdate();
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
    @SubscribeEvent
    public void onCommandReg(RegisterCommandsEvent event) {
        // Do something when the server starts
        event.getDispatcher().register(
                LiteralArgumentBuilder.<CommandSourceStack>literal("neoupdater")
                        .then(CheckCommand.reg()).then(GetCommand.reg())
        );
    }
}
