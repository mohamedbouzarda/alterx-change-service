package org.dxc.changeservice.architecture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Hexagonal architecture dependency rules")
class HexagonalArchitectureTest {

    private static final Path MAIN_JAVA = Path.of("src/main/java");
    private static final List<String> FRAMEWORK_IMPORTS = List.of(
            "import org.springframework.",
            "import jakarta.persistence.",
            "import jakarta.transaction.",
            "import jakarta.validation.",
            "import jakarta.annotation.",
            "import javax."
    );

    @Test
    void given_domain_and_application_layers_when_imports_are_checked_then_they_stay_framework_free() throws IOException {
        List<Path> violations = javaFiles().stream()
                .filter(HexagonalArchitectureTest::isInnerLayer)
                .filter(HexagonalArchitectureTest::containsFrameworkImport)
                .toList();

        assertThat(violations)
                .as("Domain and application layers must not import Spring/Jakarta framework APIs")
                .isEmpty();
    }

    @Test
    void given_domain_and_application_layers_when_imports_are_checked_then_they_do_not_depend_on_adapters_or_config() throws IOException {
        List<Path> violations = javaFiles().stream()
                .filter(HexagonalArchitectureTest::isInnerLayer)
                .filter(HexagonalArchitectureTest::containsOuterLayerImport)
                .toList();

        assertThat(violations)
                .as("Domain and application layers must not import adapters or application configuration")
                .isEmpty();
    }

    private static List<Path> javaFiles() throws IOException {
        try (var paths = Files.walk(MAIN_JAVA)) {
            return paths
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();
        }
    }

    private static boolean isInnerLayer(Path path) {
        String normalized = path.toString().replace('\\', '/');
        return normalized.contains("/domain/")
                || normalized.contains("/application/")
                || normalized.contains("/seedwork/query/");
    }

    private static boolean containsFrameworkImport(Path path) {
        String content = read(path);
        return FRAMEWORK_IMPORTS.stream().anyMatch(content::contains);
    }

    private static boolean containsOuterLayerImport(Path path) {
        String content = read(path);
        return content.contains("import org.dxc.changeservice.config.")
                || content.contains(".adapter.");
    }

    private static String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read " + path, exception);
        }
    }
}
