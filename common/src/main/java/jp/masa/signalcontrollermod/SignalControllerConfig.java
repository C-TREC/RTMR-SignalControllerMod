package jp.masa.signalcontrollermod;

import dev.architectury.platform.Platform;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * config/signalcontrollermod.properties (the 1.7.10 mod had no config).
 * <ul>
 *   <li>{@code stepwiseRise} (default false = original v1.4.0): the Toukou "server edition" (伺服器專用版) behaviour:
 *       a falling (more restrictive) aspect is applied at once, a rising one goes up one level per tick; each output
 *       signal is written once per tick.</li>
 * </ul>
 * The system property {@code -Dscm.stepwiseRise=true/false} overrides the file.
 */
public final class SignalControllerConfig {
    public static boolean stepwiseRise = false;

    private SignalControllerConfig() {
    }

    public static void load() {
        Path file = Platform.getConfigFolder().resolve("signalcontrollermod.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    p.load(r);
                }
            } else {
                p.setProperty("stepwiseRise", "false");
                Files.createDirectories(file.getParent());
                try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                    p.store(w, "SignalControllerMod. stepwiseRise=true: Toukou server edition (rising aspects one level per tick)");
                }
            }
        } catch (Exception e) {
            SignalControllerCore.LOGGER.warn("[SignalController] config {} not read: {}", file, e.toString());
        }
        stepwiseRise = Boolean.parseBoolean(System.getProperty("scm.stepwiseRise", p.getProperty("stepwiseRise", "false").trim()));
        SignalControllerCore.LOGGER.info("[SignalController] stepwiseRise = {}", stepwiseRise);
    }
}
