package com.hydrann;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Where HydrANN keeps its files.
 *
 * <ul>
 *   <li><b>Developing</b> (a pom.xml sits in the working directory): the project folder, exactly as before.</li>
 *   <li><b>Installed app</b>: a per-user folder ({@code ~/.hydrann}), so it works wherever it is launched from.</li>
 * </ul>
 * Both can be overridden with {@code -Dhydrann.home=...} and {@code -Dhydrann.models=...}.
 */
public final class AppPaths {

    private AppPaths() {}

    /** True when running from the project folder (IDE, mvn exec), false for the packaged app. */
    public static boolean isDevMode() {
        return Files.exists(Path.of("pom.xml"));
    }

    /** Root folder for the library and the index. */
    public static Path home() {
        String override = System.getProperty("hydrann.home");
        if (override != null && !override.isBlank()) {
            return Path.of(override).toAbsolutePath().normalize();
        }
        if (isDevMode()) {
            return Path.of("").toAbsolutePath().normalize();
        }
        return Path.of(System.getProperty("user.home"), ".hydrann").toAbsolutePath().normalize();
    }

    public static Path rawDocs() {
        return home().resolve("data").resolve("raw-docs");
    }

    public static Path indexDir() {
        return home().resolve("data").resolve("persisted-index");
    }

    /** Folder holding the MiniLM files (onnx/model.onnx, tokenizer.json, ...). */
    public static Path modelDir() {
        String override = System.getProperty("hydrann.models");
        if (override != null && !override.isBlank()) {
            return Path.of(override).toAbsolutePath().normalize();
        }
        return Path.of("models", "all-MiniLM-L6-v2").toAbsolutePath().normalize();
    }

    /**
     * The installed app has no console, so send System.out/err to {@code hydrann.log} in the data folder.
     * Does nothing while developing, so IDE output is unchanged.
     */
    public static void redirectLogsWhenInstalled() {
        if (isDevMode()) return;
        try {
            Files.createDirectories(home());
            PrintStream log = new PrintStream(
                    new FileOutputStream(home().resolve("hydrann.log").toFile(), true), true, StandardCharsets.UTF_8);
            System.setOut(log);
            System.setErr(log);
        } catch (IOException ignored) {
            // no log file is better than no app
        }
    }
}
