package view;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SystemAppearanceTest {

    private static Optional<SystemAppearance.CommandOutput> out(int exit, String text) {
        return Optional.of(new SystemAppearance.CommandOutput(exit, text));
    }

    @Test
    void testMacDarkLightAndUnknown() {
        assertEquals(Optional.of(true), SystemAppearance.parseMac(out(0, "Dark\n")));
        assertEquals(Optional.of(false), SystemAppearance.parseMac(out(1, "The domain/default pair does not exist")));
        assertEquals(Optional.empty(), SystemAppearance.parseMac(Optional.empty()));
    }

    @Test
    void testWindowsDarkLightAndUnknown() {
        final String key = "    AppsUseLightTheme    REG_DWORD    ";
        assertEquals(Optional.of(true), SystemAppearance.parseWindows(out(0, key + "0x0")));
        assertEquals(Optional.of(false), SystemAppearance.parseWindows(out(0, key + "0x1")));
        assertEquals(Optional.empty(), SystemAppearance.parseWindows(out(1, "ERROR")));
        assertEquals(Optional.empty(), SystemAppearance.parseWindows(Optional.empty()));
    }

    @Test
    void testLinuxPrefersColorSchemeThenThemeName() {
        assertEquals(Optional.of(true), SystemAppearance.parseLinux(out(0, "'prefer-dark'"), Optional.empty()));
        assertEquals(Optional.of(false),
                SystemAppearance.parseLinux(out(0, "'prefer-light'"), out(0, "'Adwaita-dark'")));
        assertEquals(Optional.of(true), SystemAppearance.parseLinux(out(0, "'default'"), out(0, "'Adwaita-dark'")));
        assertEquals(Optional.of(false), SystemAppearance.parseLinux(Optional.empty(), out(0, "'Adwaita'")));
        assertEquals(Optional.empty(), SystemAppearance.parseLinux(Optional.empty(), Optional.empty()));
    }
}
