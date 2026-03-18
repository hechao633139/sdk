import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ServerChannelBuildMain {
    private static final List<String> SUPPORTED_CHANNELS = Arrays.asList(
            "oppo",
            "vivo",
            "huawei"
    );

    public static void main(String[] args) throws Exception {
        log("\u6784\u5efa\u5165\u53e3\u542f\u52a8");
        if (args.length < 1) {
            throw new IllegalArgumentException(
                    "Usage: <channel|channel1,channel2,...> [debug|release]"
            );
        }

        String channelsArg = args[0];
        String buildType = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "release";
        ensureBuildType(buildType);
        log("\u8f93\u5165\u53c2\u6570\uff1achannels=" + channelsArg + "\uff0cbuildType=" + buildType);

        Set<String> channels = parseChannels(channelsArg);
        log("\u89e3\u6790\u540e\u7684\u6e20\u9053\u5217\u8868=" + channels);
        Path projectRoot = Path.of("").toAbsolutePath();
        Path generatedDir = projectRoot.resolve("tools").resolve("generated");
        Files.createDirectories(generatedDir);
        log("\u811a\u672c\u8f93\u51fa\u76ee\u5f55=" + generatedDir.toAbsolutePath());

        for (String channel : channels) {
            log("\u5f00\u59cb\u5904\u7406\u6e20\u9053=" + channel);
            Path initGradle = generatedDir.resolve("server-channel-" + channel + ".init.gradle");
            Files.writeString(
                    initGradle,
                    buildInitGradle(channel),
                    StandardCharsets.UTF_8
            );
            log("\u6ce8\u5165\u811a\u672c\u5df2\u751f\u6210=" + initGradle.toAbsolutePath());

            String task = "assemble" + capitalize(channel) + capitalize(buildType);
            runGradle(projectRoot, initGradle, task, channel);
            log("\u6e20\u9053\u6784\u5efa\u5b8c\u6210\uff1achannel=" + channel + "\uff0ctask=" + task);
        }
        log("\u5168\u90e8\u6e20\u9053\u6784\u5efa\u5b8c\u6210");
    }

    private static Set<String> parseChannels(String channelsArg) {
        String[] parts = channelsArg.split(",");
        Set<String> channels = new LinkedHashSet<>();
        for (String part : parts) {
            String channel = part.trim().toLowerCase(Locale.ROOT);
            if (channel.isEmpty()) {
                continue;
            }
            if (!isSupportedChannel(channel)) {
                throw new IllegalArgumentException("Unsupported channel: " + channel);
            }
            channels.add(channel);
        }
        if (channels.isEmpty()) {
            throw new IllegalArgumentException("No valid channel found");
        }
        return channels;
    }

    private static String buildInitGradle(String channel) {
        String sdkClass = sdkClassByChannel(channel);
        List<String> lines = new ArrayList<>();
        lines.add("gradle.beforeProject { p ->");
        lines.add("    if (p.path == \":app\") {");
        lines.add("        p.pluginManager.withPlugin(\"com.android.application\") {");
        lines.add("            def androidExt = p.extensions.getByName(\"android\")");
        lines.add("            androidExt.productFlavors.all { flavor ->");
        lines.add("                if (flavor.name == \"" + channel + "\") {");
        lines.add("                    flavor.buildConfigField \"String\", \"CHANNEL\", \"\\\"" + channel + "\\\"\"");
        lines.add("                    flavor.manifestPlaceholders[\"channel\"] = \"" + channel + "\"");
        lines.add("                }");
        lines.add("            }");
        lines.add("        }");
        lines.add("    }");
        lines.add("    if (p.path == \":sdk-core\") {");
        lines.add("        p.pluginManager.withPlugin(\"com.android.library\") {");
        lines.add("            def androidExt = p.extensions.getByName(\"android\")");
        lines.add("            androidExt.productFlavors.all { flavor ->");
        lines.add("                if (flavor.name == \"" + channel + "\") {");
        lines.add("                    flavor.buildConfigField \"String\", \"SDK_IMPL_CLASS\", \"\\\"" + sdkClass + "\\\"\"");
        lines.add("                }");
        lines.add("            }");
        lines.add("        }");
        lines.add("    }");
        lines.add("}");
        return String.join("\n", lines) + "\n";
    }

    private static void runGradle(Path projectRoot, Path initGradle, String task, String channel)
            throws IOException, InterruptedException {
        boolean isWindows = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
        String gradleCmd = isWindows ? "gradlew.bat" : "./gradlew";
        List<String> command = new ArrayList<>();
        command.add(gradleCmd);
        command.add("-I");
        command.add(initGradle.toAbsolutePath().toString());
        command.addAll(buildChannelDependencyArgs(channel));
        command.add(task);
        log("\u6267\u884c Gradle \u547d\u4ee4: " + String.join(" ", command));
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(projectRoot.toFile());
        pb.inheritIO();
        int exitCode = pb.start().waitFor();
        if (exitCode != 0) {
            log("Gradle \u6784\u5efa\u5931\u8d25\uff0cexitCode=" + exitCode);
            throw new RuntimeException("Gradle build failed, exitCode=" + exitCode);
        }
        log("Gradle \u6784\u5efa\u6210\u529f\uff0ctask=" + task);
    }

    private static List<String> buildChannelDependencyArgs(String channel) {
        List<String> args = new ArrayList<>();
        String selectedMaven = resolveServerChannelDependency(channel);
        for (String supportedChannel : SUPPORTED_CHANNELS) {
            String key = dependencyPropertyKey(supportedChannel);
            if (supportedChannel.equals(channel)) {
                if (selectedMaven != null && !selectedMaven.isBlank()) {
                    args.add("-P" + key + "=" + selectedMaven);
                    log("\u670d\u52a1\u7aef\u6a21\u62df\u6ce8\u5165 Maven: " + key + "=" + selectedMaven);
                } else {
                    log("\u672a\u627e\u5230\u670d\u52a1\u7aef Maven\uff0c\u4f7f\u7528\u5de5\u7a0b\u9ed8\u8ba4\u503c: " + key);
                }
            } else {
                args.add("-P" + key + "=");
            }
        }
        return args;
    }

    private static String resolveServerChannelDependency(String channel) {
        String propertyName = "server.dependency." + channel;
        String fromJvmArg = System.getProperty(propertyName);
        if (fromJvmArg != null && !fromJvmArg.isBlank()) {
            return fromJvmArg.trim();
        }
        String envName = "SERVER_DEPENDENCY_" + channel.toUpperCase(Locale.ROOT);
        String fromEnv = System.getenv(envName);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return null;
    }

    private static String dependencyPropertyKey(String channel) {
        return "channel." + channel + ".dependency";
    }

    private static void ensureBuildType(String buildType) {
        if (!buildType.equals("debug") && !buildType.equals("release")) {
            throw new IllegalArgumentException("Unsupported buildType: " + buildType);
        }
    }

    private static boolean isSupportedChannel(String channel) {
        return SUPPORTED_CHANNELS.contains(channel);
    }

    private static String sdkClassByChannel(String channel) {
        switch (channel) {
            case "oppo":
                return "com.sdk.core.OppoChannelSdk";
            case "vivo":
                return "com.sdk.core.VivoChannelSdk";
            case "huawei":
                return "com.sdk.core.HuaweiChannelSdk";
            default:
                throw new IllegalArgumentException("Unsupported channel: " + channel);
        }
    }

    private static String capitalize(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private static void log(String message) {
        System.out.println("[\u6e20\u9053\u6784\u5efa\u5668] " + message);
    }
}
