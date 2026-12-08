package architecture;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Dependency Rule as a test instead of a promise.
 * <p>
 * A file in an inner layer must not import anything from an outer one. The
 * course's own advice is to look at the imports at the top of each source file;
 * this does that for every file, on every build.
 */
class DependencyRuleTest {

    private static final Path SOURCE = Paths.get("src", "main", "java");
    private static final String IMPORT = "import ";

    @Test
    void testEntityDoesNotDependOnOuterLayers() throws IOException {
        assertNothingFrom("entity", List.of(
                "javax.swing", "java.awt", "org.json", "okhttp3",
                "java.net", "java.nio.file",
                "data_access", "interface_adapter", "view", "app"));
    }

    @Test
    void testUseCaseDoesNotDependOnOuterLayers() throws IOException {
        assertNothingFrom("use_case", List.of(
                "javax.swing", "java.awt", "org.json", "okhttp3",
                "java.nio.file",
                "data_access", "interface_adapter", "view", "app"));
    }

    @Test
    void testInterfaceAdapterDoesNotDependOnEntities() throws IOException {
        assertNothingFrom("interface_adapter", List.of("entity"));
    }

    private static void assertNothingFrom(String layer, List<String> forbidden) throws IOException {
        final List<String> problems = new ArrayList<>();

        try (Stream<Path> files = Files.walk(SOURCE.resolve(layer))) {
            final List<Path> sources = files
                    .filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());

            for (Path file : sources) {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    final String trimmed = line.trim();
                    if (trimmed.startsWith(IMPORT)) {
                        problems.addAll(offences(file, trimmed, forbidden));
                    }
                }
            }
        }

        assertTrue(problems.isEmpty(),
                "The Dependency Rule is broken:" + System.lineSeparator()
                        + String.join(System.lineSeparator(), problems));
    }

    private static List<String> offences(Path file, String importLine, List<String> forbidden) {
        final List<String> found = new ArrayList<>();
        for (String prefix : forbidden) {
            if (importLine.startsWith(IMPORT + prefix)) {
                found.add("  " + file + ": " + importLine);
            }
        }
        return found;
    }
}
