package github.vanes430.mvnwrapperbridge.common;

import java.util.Locale;

public class PlatformUtils {
    public enum OS { WINDOWS, LINUX, MACOS, UNKNOWN }
    public static OS getOS() {
        String osName = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (osName.contains("win")) return OS.WINDOWS;
        if (osName.contains("nux") || osName.contains("nix")) return OS.LINUX;
        if (osName.contains("mac")) return OS.MACOS;
        return OS.UNKNOWN;
    }
}
