package view;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Asks the operating system whether it is set to dark mode, using the tools
 * that ship with it. Nothing outside the JDK is needed.
 */
final class SystemAppearance {

    private static final int TIMEOUT_SECONDS = 2;

    private SystemAppearance() {
        // Utility class.
    }

    /**
     * Asks the operating system for its appearance. This starts a process, so
     * it must not be called on the Swing event thread.
     * @return true for dark, false for light, empty when it cannot be told
     */
    static Optional<Boolean> isDark() {
        final String os = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH);
        final Optional<Boolean> result;
        if (os.contains("mac")) {
            result = parseMac(run("defaults", "read", "-g", "AppleInterfaceStyle"));
        }
        else if (os.contains("win")) {
            result = parseWindows(run("reg", "query",
                    "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                    "/v", "AppsUseLightTheme"));
        }
        else {
            result = parseLinux(run("gsettings", "get", "org.gnome.desktop.interface", "color-scheme"),
                    run("gsettings", "get", "org.gnome.desktop.interface", "gtk-theme"));
        }
        return result;
    }

    /**
     * Reads the answer of {@code defaults read -g AppleInterfaceStyle}. The key
     * only exists in dark mode, so a failed read means light mode.
     * @param output what the command printed, empty if it could not run
     * @return true for dark, false for light, empty if the command did not run
     */
    static Optional<Boolean> parseMac(Optional<CommandOutput> output) {
        return output.map(out -> out.exitCode == 0 && out.text.toLowerCase(Locale.ENGLISH).contains("dark"));
    }

    /**
     * Reads the answer of {@code reg query ... AppsUseLightTheme}.
     * @param output what the command printed, empty if it could not run
     * @return true for dark, false for light, empty if it cannot be told
     */
    static Optional<Boolean> parseWindows(Optional<CommandOutput> output) {
        Optional<Boolean> result = Optional.empty();
        if (output.isPresent() && output.get().exitCode == 0) {
            final String text = output.get().text;
            if (text.contains("0x0")) {
                result = Optional.of(true);
            }
            else if (text.contains("0x1")) {
                result = Optional.of(false);
            }
        }
        return result;
    }

    /**
     * Reads the answers of the GNOME settings. The color scheme is preferred;
     * the name of the GTK theme is the fallback for older desktops.
     * @param scheme the color-scheme answer
     * @param theme the gtk-theme answer
     * @return true for dark, false for light, empty if it cannot be told
     */
    static Optional<Boolean> parseLinux(Optional<CommandOutput> scheme, Optional<CommandOutput> theme) {
        Optional<Boolean> result = Optional.empty();
        if (scheme.isPresent() && scheme.get().exitCode == 0) {
            final String text = scheme.get().text.toLowerCase(Locale.ENGLISH);
            if (text.contains("dark")) {
                result = Optional.of(true);
            }
            else if (text.contains("light")) {
                result = Optional.of(false);
            }
        }
        if (result.isEmpty() && theme.isPresent() && theme.get().exitCode == 0) {
            result = Optional.of(theme.get().text.toLowerCase(Locale.ENGLISH).contains("dark"));
        }
        return result;
    }

    private static Optional<CommandOutput> run(String... command) {
        Optional<CommandOutput> result = Optional.empty();
        try {
            final Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            if (process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                final String text = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                result = Optional.of(new CommandOutput(process.exitValue(), text));
            }
            else {
                process.destroyForcibly();
            }
        }
        catch (IOException ex) {
            // The tool does not exist on this machine, so the appearance is unknown.
            result = Optional.empty();
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return result;
    }

    /**
     * What a command printed and how it ended.
     */
    static final class CommandOutput {
        private final int exitCode;
        private final String text;

        CommandOutput(int exitCode, String text) {
            this.exitCode = exitCode;
            this.text = text;
        }
    }
}
