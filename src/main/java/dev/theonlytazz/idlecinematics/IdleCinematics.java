package dev.theonlytazz.idlecinematics;

import dev.theonlytazz.idlecinematics.client.ClientBootstrap;
import dev.theonlytazz.idlecinematics.network.StructureNetwork;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(IdleCinematics.MOD_ID)
public final class IdleCinematics {
    public static final String MOD_ID = "idlecinematics";

    public IdleCinematics(ModContainer container) {
        StructureNetwork.register(container.getEventBus());
        if (FMLEnvironment.getDist() == Dist.CLIENT) ClientBootstrap.initialize(container);
    }
}
