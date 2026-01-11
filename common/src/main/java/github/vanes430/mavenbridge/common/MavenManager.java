package github.vanes430.mavenbridge.common;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class MavenManager {
    private final Path rootDir;
    private final BridgeLogger logger;
    private static final String GITHUB_API_LATEST = "https://api.github.com/repos/apache/maven/releases/latest";

    public MavenManager(Path rootDir, BridgeLogger logger) {
        this.rootDir = rootDir;
        this.logger = logger;
    }

    public void checkAndCleanup() {
        new Thread(() -> {
            try {
                if (!Files.exists(rootDir)) return;

                String response = BridgeUtils.fetchUrl(GITHUB_API_LATEST);
                Pattern pattern = Pattern.compile("\"tag_name\"\\s*:\\s*\"maven-([0-9.]+)\"");
                Matcher matcher = pattern.matcher(response);
                
                if (!matcher.find()) return;

                String latestVersion = matcher.group(1);
                Path expectedHome = rootDir.resolve("apache-maven-" + latestVersion);

                boolean removed = false;
                try (Stream<Path> list = Files.list(rootDir)) {
                    List<Path> oldOnes = list.filter(p -> p.getFileName().toString().startsWith("apache-maven-") && !p.equals(expectedHome)).toList();
                    for (Path p : oldOnes) {
                        deleteDirectory(p);
                        removed = true;
                    }
                }

                if (removed) {
                    logger.error("§c[MavenBridge] Outdated Maven removed. Please run §f/mvn setup§c to install " + latestVersion);
                }
            } catch (Exception ignored) {}
        }).start();
    }

    private void deleteDirectory(Path path) {
        try (Stream<Path> walk = Files.walk(path)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) {}
            });
        } catch (IOException ignored) {}
    }

    public void setupMaven() throws IOException {
        if (!Files.exists(rootDir)) Files.createDirectories(rootDir);
        String response = BridgeUtils.fetchUrl(GITHUB_API_LATEST);
        Pattern pattern = Pattern.compile("\"tag_name\"\\s*:\\s*\"maven-([0-9.]+)\"");
        Matcher matcher = pattern.matcher(response);
        if (!matcher.find()) throw new IOException("Version not found.");

        String version = matcher.group(1);
        Path mavenHome = rootDir.resolve("apache-maven-" + version);
        if (Files.exists(mavenHome)) {
            logger.info("§aMaven " + version + " is already installed.");
            return;
        }

        String url = "https://dlcdn.apache.org/maven/maven-3/" + version + "/binaries/apache-maven-" + version + "-bin.tar.gz";
        Path tar = rootDir.resolve("maven.tar.gz");
        logger.info("§eDownloading Maven " + version + "...");
        BridgeUtils.downloadFile(url, tar);
        logger.info("§eExtracting...");
        BridgeUtils.extractTarGz(tar, rootDir);
        Files.delete(tar);
        
        if (PlatformUtils.getOS() != PlatformUtils.OS.WINDOWS) {
            mavenHome.resolve("bin/mvn").toFile().setExecutable(true);
        }
        logger.info("§aMaven " + version + " is ready!");
    }

    public void runMaven(List<String> rawArgs) {
        boolean suppress = false;
        long timeout = 0;
        List<String> mvnArgs = new ArrayList<>();
        
        // Parse flags
        for (String arg : rawArgs) {
            if (arg.equalsIgnoreCase("--suppress")) {
                suppress = true;
            } else if (arg.startsWith("--timeout=")) {
                try {
                    timeout = Long.parseLong(arg.split("=")[1]);
                } catch (Exception e) {
                    logger.warning("§cInvalid timeout format, ignoring.");
                }
            } else {
                mvnArgs.add(arg);
            }
        }

        try {
            Path mavenHome = Files.list(rootDir)
                .filter(p -> p.getFileName().toString().startsWith("apache-maven-"))
                .findFirst().orElse(null);

            if (mavenHome == null) {
                logger.error("§cMaven not installed. Run /mvn setup");
                return;
            }

            // Always run from server root. User can use -f to target other directories.
            Path workingDir = Paths.get(".").toAbsolutePath().normalize();

            String mvnCmd = PlatformUtils.getOS() == PlatformUtils.OS.WINDOWS ? "mvn.cmd" : "mvn";
            Path mvnPath = mavenHome.resolve("bin").resolve(mvnCmd);

            List<String> command = new ArrayList<>();
            command.add(mvnPath.toAbsolutePath().toString());
            command.addAll(mvnArgs);

            logger.info("§eRunning: §f" + String.join(" ", mvnArgs));
            
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(workingDir.toFile());

            Process process = pb.start();
            streamOutput(process.getInputStream(), "§f", suppress);
            streamOutput(process.getErrorStream(), "§c", suppress);

            boolean finished = true;
            if (timeout > 0) {
                finished = process.waitFor(timeout, TimeUnit.SECONDS);
            } else {
                process.waitFor();
            }

            if (!finished) {
                process.destroyForcibly();
                logger.error("§cKilled after " + timeout + "s timeout.");
            } else {
                int code = process.exitValue();
                if (code == 0) logger.info("§aSUCCESS");
                else logger.error("§cFAILED (Code: " + code + ")");
            }
        } catch (Exception e) {
            logger.error("§cExecution error: " + e.getMessage());
        }
    }

    private void streamOutput(java.io.InputStream is, String prefix, boolean silent) {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!silent) logger.info(prefix + line);
                }
            } catch (IOException ignored) {}
        }).start();
    }
}
