package org.dxc.changeservice.architecture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Hexagonal architecture dependency rules")
class HexagonalArchitectureTest {

    private static final Path MAIN_JAVA = Path.of("src/main/java");
    private static final Path TEST_JAVA = Path.of("src/test/java");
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

    @Test
    void given_neutral_packages_when_imports_are_checked_then_they_do_not_depend_on_change_bounded_context() throws IOException {
        List<Path> violations = allJavaFiles().stream()
                .filter(HexagonalArchitectureTest::isNeutralPackage)
                .filter(HexagonalArchitectureTest::containsChangeBoundedContextImport)
                .toList();

        assertThat(violations)
                .as("Neutral packages (shared, platform) in main and test must never depend on the change bounded context")
                .isEmpty();
    }

    private static List<Path> javaFiles() throws IOException {
        try (var paths = Files.walk(MAIN_JAVA)) {
            return paths
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();
        }
    }

    private static List<Path> allJavaFiles() throws IOException {
        List<Path> files = new ArrayList<>();
        if (Files.exists(MAIN_JAVA)) {
            try (var paths = Files.walk(MAIN_JAVA)) {
                files.addAll(paths.filter(path -> path.toString().endsWith(".java")).toList());
            }
        }
        if (Files.exists(TEST_JAVA)) {
            try (var paths = Files.walk(TEST_JAVA)) {
                files.addAll(paths.filter(path -> path.toString().endsWith(".java")).toList());
            }
        }
        return files;
    }

    private static boolean isInnerLayer(Path path) {
        String normalized = path.toString().replace('\\', '/');
        return normalized.contains("/domain/")
                || normalized.contains("/application/")
                || normalized.contains("/shared/pagination/");
    }

    private static boolean isNeutralPackage(Path path) {
        String normalized = path.toString().replace('\\', '/');
        return normalized.contains("/org/dxc/changeservice/shared/")
                || normalized.contains("/org/dxc/changeservice/platform/");
    }

    private static boolean containsFrameworkImport(Path path) {
        String content = read(path);
        return FRAMEWORK_IMPORTS.stream().anyMatch(content::contains);
    }

    private static boolean containsOuterLayerImport(Path path) {
        String content = read(path);
        return content.contains("import org.dxc.changeservice.platform.config.")
                || content.contains("import org.dxc.changeservice.config.")
                || content.contains(".adapter.");
    }

    private static boolean containsChangeBoundedContextImport(Path path) {
        String content = read(path);
        return content.contains("import org.dxc.changeservice.change.");
    }

    private static String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read " + path, exception);
        }
    }
}
