package org.sebsy.compta.infra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads mandatory configuration: the environment of the run first, then a {@code .env} file at the
 * project root.
 *
 * <p>Credentials never appear in the code or in a versioned file. The {@code .env} file is ignored
 * by Git ({@code *.env} in {@code .gitignore}); it exists so that the IDE and {@code mvn test} see
 * the same values without a run configuration or a command prefix. A missing value fails at once,
 * with a message that names it, instead of a driver error three layers further down.
 */
public final class Env {

    private static final Path FILE = Path.of(".env");

    private static Map<String, String> file;

    private Env() {
    }

    public static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = fromFile().get(name);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("""
                    %s absente : ni variable d'environnement, ni ligne %s=… dans %s.
                    Créez ce fichier à la racine du projet (le .gitignore du TP 01 l'exclut), une ligne par variable :
                    DB_URL, DB_USER et DB_PASSWORD."""
                    .formatted(name, name, FILE.toAbsolutePath()));
        }
        return value;
    }

    private static synchronized Map<String, String> fromFile() {
        if (file == null) {
            file = Files.isRegularFile(FILE) ? parse(FILE) : Map.of();
        }
        return file;
    }

    // KEY=VALUE per line; # comments; the value may be quoted, as in a shell export.
    private static Map<String, String> parse(Path path) {
        Map<String, String> values = new HashMap<>();
        try {
            for (String line : Files.readAllLines(path)) {
                // Notepad saves UTF-8 with a BOM, which would glue itself to the first key.
                String l = line.replace("\uFEFF", "").strip();
                int eq = l.indexOf('=');
                if (l.isEmpty() || l.startsWith("#") || eq < 1) {
                    continue;
                }
                String key = l.substring(0, eq).strip();
                if (key.startsWith("export ")) {
                    key = key.substring("export ".length()).strip();
                }
                values.put(key, unquote(l.substring(eq + 1).strip()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture impossible de " + path.toAbsolutePath(), e);
        }
        return Map.copyOf(values);
    }

    private static String unquote(String v) {
        boolean quoted = v.length() >= 2
                && (v.startsWith("'") && v.endsWith("'") || v.startsWith("\"") && v.endsWith("\""));
        return quoted ? v.substring(1, v.length() - 1) : v;
    }
}
