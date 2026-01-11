package github.vanes430.mvnwrapperbridge.spigot;

import github.vanes430.mvnwrapperbridge.common.BridgeLogger;
import github.vanes430.mvnwrapperbridge.common.MavenManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import java.nio.file.Paths;

public class MvnWrapperBridgeSpigot extends JavaPlugin {
    private MavenManager mavenManager;

    @Override
    public void onEnable() {
        BridgeLogger logger = new BridgeLogger() {
            @Override public void info(String m) { Bukkit.getConsoleSender().sendMessage("§b[MvnBridge] " + m); }
            @Override public void warning(String m) { Bukkit.getConsoleSender().sendMessage("§b[MvnBridge] §e" + m); }
            @Override public void error(String m) { Bukkit.getConsoleSender().sendMessage("§b[MvnBridge] §c" + m); }
        };

        // Use 'mvnwrapperbridge/maven' relative to server root
        mavenManager = new MavenManager(Paths.get("mvnwrapperbridge/maven"), logger);
        getCommand("mvn").setExecutor(new MvnCommand(mavenManager));
        
        mavenManager.checkAndCleanup();
    }
}
