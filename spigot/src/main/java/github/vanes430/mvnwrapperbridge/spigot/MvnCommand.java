package github.vanes430.mvnwrapperbridge.spigot;

import github.vanes430.mvnwrapperbridge.common.MavenManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MvnCommand implements TabExecutor {
    private final MavenManager manager;

    public MvnCommand(MavenManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mvnbridge.admin")) {
            sender.sendMessage("§cYou do not have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§b[MvnBridge] §fAvailable commands:");
            sender.sendMessage("§f/mvn setup §7- Install/Update Maven");
            sender.sendMessage("§f/mvn cmd <args...> [path] §7- Run Maven command");
            return true;
        }

        if (args[0].equalsIgnoreCase("setup")) {
            new Thread(() -> {
                try {
                    manager.setupMaven();
                } catch (Exception e) {
                    sender.sendMessage("§cSetup failed: " + e.getMessage());
                }
            }).start();
            return true;
        }

        if (args[0].equalsIgnoreCase("cmd")) {
            if (args.length < 2) {
                sender.sendMessage("§cUsage: /mvn cmd [args...] [path]");
                return true;
            }
            // Execute in async thread (safe for Folia/Spigot since it's external process)
            String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
            new Thread(() -> manager.runMaven(Arrays.asList(subArgs))).start();
            return true;
        }

        sender.sendMessage("§cUnknown subcommand. Use /mvn for help.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("mvnbridge.admin")) return Collections.emptyList();

        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            StringUtil.copyPartialMatches(args[0], Arrays.asList("setup", "cmd"), completions);
        } else if (args.length > 1 && args[0].equalsIgnoreCase("cmd")) {
            // Suggest common maven flags and goals
            List<String> suggestions = Arrays.asList(
                "clean", "install", "package", "verify", "compile",
                "--version", "--suppress", "--timeout=", "-f"
            );
            StringUtil.copyPartialMatches(args[args.length - 1], suggestions, completions);
        }
        Collections.sort(completions);
        return completions;
    }
}