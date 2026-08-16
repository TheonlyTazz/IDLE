package dev.theonlytazz.idlecinematics.client;

import dev.theonlytazz.idlecinematics.api.CinematicLandmarks;
import dev.theonlytazz.idlecinematics.api.CinematicPresets;
import dev.theonlytazz.idlecinematics.api.CinematicStructures;
import dev.theonlytazz.idlecinematics.client.profile.TemporaryClientProfile;
import dev.theonlytazz.idlecinematics.client.structure.StructureSyncClient;
import dev.theonlytazz.idlecinematics.config.ClientConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Isolates every physical-client class from the optional dedicated-server entry point. */
public final class ClientBootstrap {
    private ClientBootstrap() {}

    public static void initialize(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class,
                (modContainer, parent) -> new IdleSettingsScreen(parent));
        CinematicPresets.bootstrap();
        CinematicLandmarks.bootstrap();
        CinematicStructures.bootstrap();
        container.getEventBus().addListener(ClientBootstrap::onClientSetup);
        container.getEventBus().addListener(StructureSyncClient::registerPayloadHandler);
        TemporaryClientProfile.recoverAtStartup();
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CinematicLandmarks.completeRegistration();
            CinematicStructures.completeRegistration();
            CinematicPresets.completeRegistration();
        });
    }
}
