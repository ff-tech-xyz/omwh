package xyz.pyrehaven.omwh.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import xyz.pyrehaven.omwh.Omwh;

/** NeoForge start-up: hand over the config folder and forward NeoForge's server events. */
@Mod(Omwh.MOD_ID)
public final class OmwhNeoForge {
    public OmwhNeoForge() {
        Omwh omwh = Omwh.init(FMLPaths.CONFIGDIR.get());
        var bus = NeoForge.EVENT_BUS;

        bus.addListener(RegisterCommandsEvent.class, e -> omwh.registerCommands(e.getDispatcher()));
        bus.addListener(PlayerEvent.PlayerLoggedInEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer player) omwh.playerJoined(player);
        });
        bus.addListener(PlayerEvent.PlayerLoggedOutEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer player) omwh.playerLeft(player);
        });
        bus.addListener(PlayerEvent.PlayerRespawnEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer player) omwh.playerRespawned(player);
        });
        bus.addListener(ServerTickEvent.Post.class, e -> omwh.serverTick(e.getServer()));
        bus.addListener(ServerStoppedEvent.class, e -> omwh.serverStopped());
        bus.addListener(LivingDamageEvent.Post.class, e ->
                omwh.afterDamage(e.getEntity(), e.getSource(), e.getInflictedDamage(), e.getBlockedDamage() > 0));
        // Lowest priority and skipped if another mod cancels the death, to match Fabric's AFTER_DEATH.
        bus.addListener(EventPriority.LOWEST, false, LivingDeathEvent.class, e ->
                omwh.afterDeath(e.getEntity(), e.getSource()));
    }
}
