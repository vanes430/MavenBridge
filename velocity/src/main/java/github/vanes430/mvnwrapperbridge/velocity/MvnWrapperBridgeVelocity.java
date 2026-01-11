package github.vanes430.mvnwrapperbridge.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import github.vanes430.mvnwrapperbridge.common.BridgeLogger;
import github.vanes430.mvnwrapperbridge.common.MavenManager;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Plugin(id = "mvnwrapperbridge", name = "MvnWrapperBridge", version = "1.0.0")
public class MvnWrapperBridgeVelocity {
    private final ProxyServer server;
    private final Path dataDirectory;
    private MavenManager mavenManager;

    @Inject
    public MvnWrapperBridgeVelocity(ProxyServer server, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        BridgeLogger logger = new BridgeLogger() {
            @Override public void info(String m) { server.getConsoleCommandSource().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§b[MvnBridge] " + m)); }
            @Override public void warning(String m) { server.getConsoleCommandSource().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§b[MvnBridge] §e" + m)); }
            @Override public void error(String m) { server.getConsoleCommandSource().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§b[MvnBridge] §c" + m)); }
        };

        // Use 'mvnwrapperbridge/maven' relative to server root
        mavenManager = new MavenManager(java.nio.file.Paths.get("mvnwrapperbridge/maven"), logger);
        server.getCommandManager().register("mvn", new MvnVelocityCommand(mavenManager));
        
        mavenManager.checkAndCleanup();
    }

    private static class MvnVelocityCommand implements SimpleCommand {
        private final MavenManager manager;
        MvnVelocityCommand(MavenManager m) { this.manager = m; }

        @Override
        public void execute(Invocation invocation) {
            if (!invocation.source().hasPermission("mvnbridge.admin")) {
                invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§cYou do not have permission to use this command."));
                return;
            }

            String[] args = invocation.arguments();
            if (args.length == 0) {
                invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§b[MvnBridge] §fAvailable commands:"));
                invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§f/mvn setup §7- Install/Update Maven"));
                invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§f/mvn cmd <args...> [path] §7- Run Maven command"));
                return;
            }

            if (args[0].equalsIgnoreCase("setup")) {
                new Thread(() -> {
                    try { manager.setupMaven(); } 
                    catch (Exception e) { 
                        invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§cSetup failed: " + e.getMessage())); 
                    }
                }).start();
            } else if (args[0].equalsIgnoreCase("cmd")) {
                if (args.length < 2) {
                    invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§cUsage: /mvn cmd [args...] [path]"));
                    return;
                }
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                new Thread(() -> manager.runMaven(Arrays.asList(subArgs))).start();
            } else {
                invocation.source().sendMessage(LegacyComponentSerializer.legacySection().deserialize("§cUnknown subcommand. Use /mvn for help."));
            }
        }

        @Override
        public List<String> suggest(Invocation invocation) {
            String[] args = invocation.arguments();
            if (!invocation.source().hasPermission("mvnbridge.admin")) return List.of();

            if (args.length <= 1) {
                return List.of("setup", "cmd").stream()
                        .filter(s -> s.startsWith(args.length == 1 ? args[0] : ""))
                        .collect(Collectors.toList());
            }

            if (args[0].equalsIgnoreCase("cmd")) {
                 List<String> suggestions = List.of(
                    "clean", "install", "package", "verify", "compile",
                    "--version", "--suppress", "--timeout=", "-f"
                );
                String lastArg = args[args.length - 1];
                return suggestions.stream()
                        .filter(s -> s.startsWith(lastArg))
                        .collect(Collectors.toList());
            }

            return List.of();
        }

        @Override
        public boolean hasPermission(Invocation invocation) {
            return invocation.source().hasPermission("mvnbridge.admin");
        }
    }
}
