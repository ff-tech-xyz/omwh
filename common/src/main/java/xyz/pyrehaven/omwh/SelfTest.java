package xyz.pyrehaven.omwh;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A quick start-up check used to test the finished jar on every supported version and loader.
 * Only runs when the server is started with -Domwh.selfTest=true. Once the server is ticking it
 * checks that /home and /spawn are registered, prints PASSED or FAILED to the log, and stops
 * the server.
 */
final class SelfTest {
    static final boolean ENABLED = Boolean.getBoolean("omwh.selfTest");
    private static final Logger LOGGER = LoggerFactory.getLogger("omwh");
    /**
     * The dispatcher the loader last handed to {@link Omwh#registerCommands}. Commands.getDispatcher()
     * is gone in Minecraft 26.4, so the self-test checks this one instead. It is the tree the
     * server builds its commands from, on every version from 26.1 to 26.4.
     */
    static volatile CommandDispatcher<CommandSourceStack> dispatcher;
    private static int ticks;
    private static boolean done;

    private SelfTest() {}

    static void tick(MinecraftServer server, OmwhConfig config) {
        if (!ENABLED || done || ++ticks < 40) return;
        done = true;
        try {
            check(dispatcher != null, "OMWH's commands were handed a dispatcher");
            var root = dispatcher.getRoot();
            check(root.getChild(config.homeCommand) != null, "/" + config.homeCommand + " is registered");
            check(root.getChild(config.spawnCommand) != null, "/" + config.spawnCommand + " is registered");
            check(server.overworld() != null, "the Overworld is loaded");
            LOGGER.info("OMWH SELF-TEST PASSED on Minecraft {}", server.getServerVersion());
        } catch (AssertionError | RuntimeException e) {
            LOGGER.error("OMWH SELF-TEST FAILED: {}", e.getMessage(), e);
        }
        server.halt(false);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
        LOGGER.info("OMWH self-test: {}", what);
    }
}
