package xyz.pyrehaven.omwh.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import xyz.pyrehaven.omwh.Omwh;

/** Fabric start-up: hand over the config folder and forward Fabric API's server events. */
public final class OmwhFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Omwh omwh = Omwh.init(FabricLoader.getInstance().getConfigDir());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                omwh.registerCommands(dispatcher));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> omwh.playerJoined(handler.player));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> omwh.playerLeft(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> omwh.playerRespawned(oldPlayer));
        ServerTickEvents.END_SERVER_TICK.register(omwh::serverTick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> omwh.serverStopped());
        // Fabric doesn't send AFTER_DAMAGE for a fatal hit; AFTER_DEATH covers that.
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) ->
                omwh.afterDamage(entity, source, damage, blocked));
        ServerLivingEntityEvents.AFTER_DEATH.register(omwh::afterDeath);
    }
}
