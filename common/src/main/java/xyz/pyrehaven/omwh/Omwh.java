package xyz.pyrehaven.omwh;

import com.mojang.brigadier.CommandDispatcher;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * OMWH's start-up, shared by Fabric and NeoForge.
 *
 * Each loader only creates this with its config folder and forwards its own server events to
 * the methods below. Everything else is plain Minecraft code, so it runs the same on both.
 */
public final class Omwh {
    public static final String MOD_ID = "omwh";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final OmwhConfig config;
    private final Cooldowns cooldowns;
    private final OmwhCommands commands;

    private Omwh(OmwhConfig config) {
        this.config = config;
        this.cooldowns = new Cooldowns(config);
        this.commands = new OmwhCommands(config, cooldowns);
    }

    /** Reads (or writes the default) {@code omwh.json} in the loader's config folder. */
    public static Omwh init(Path configDir) {
        Omwh omwh = new Omwh(OmwhConfig.load(configDir.resolve("omwh.json")));
        LOGGER.info("OMWH commands ready: /{}, /{}", omwh.config.homeCommand, omwh.config.spawnCommand);
        return omwh;
    }

    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        commands.register(dispatcher);
        SelfTest.dispatcher = dispatcher;
    }

    public void playerJoined(ServerPlayer player) {
        cooldowns.recordJoin(player.getUUID());
    }

    public void playerLeft(ServerPlayer player) {
        cooldowns.remove(player.getUUID());
        commands.cancelPending(player.getUUID());
    }

    public void playerRespawned(ServerPlayer player) {
        commands.cancelPending(player.getUUID());
    }

    public void serverTick(MinecraftServer server) {
        commands.tick();
        SelfTest.tick(server, config);
    }

    public void serverStopped() {
        commands.clearPending();
    }

    /** A living entity took damage and survived. */
    public void afterDamage(LivingEntity entity, DamageSource source, float damageTaken, boolean blocked) {
        if (entity instanceof ServerPlayer victim) {
            cooldowns.afterDamage(victim.getUUID(), playerAttacker(source), damageTaken, blocked);
        }
    }

    /** A living entity died. */
    public void afterDeath(LivingEntity entity, DamageSource source) {
        if (entity instanceof ServerPlayer victim) {
            cooldowns.afterDeath(victim.getUUID(), playerAttacker(source));
        }
    }

    private static UUID playerAttacker(DamageSource source) {
        return source.getEntity() instanceof ServerPlayer attacker ? attacker.getUUID() : null;
    }
}
