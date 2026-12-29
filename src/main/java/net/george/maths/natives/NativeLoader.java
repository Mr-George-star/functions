package net.george.maths.natives;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class NativeLoader {
    private static final String LIBRARY_NAME = "functions_native";
    private static final String RESOURCE_PATH = "/native/windows-x86_64/" + LIBRARY_NAME + ".dll";

    private static boolean loaded;

    private NativeLoader() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        verifyPlatform();
        try (InputStream input = NativeLoader.class.getResourceAsStream(RESOURCE_PATH)) {
            if (input == null) {
                throw new UnsatisfiedLinkError("Native library not found: " + RESOURCE_PATH);
            }
            Path libraryPath = Files.createTempFile(LIBRARY_NAME, ".dll");
            Files.copy(input, libraryPath, StandardCopyOption.REPLACE_EXISTING);
            libraryPath.toFile().deleteOnExit();
            System.load(libraryPath.toAbsolutePath().toString());
            loaded = true;
        } catch (IOException exception) {
            UnsatisfiedLinkError error = new UnsatisfiedLinkError("Failed to extract native library: " + exception.getMessage());
            error.initCause(exception);
            throw error;
        }
    }

    private static void verifyPlatform() {
        String os = System.getProperty("os.name").toLowerCase();
        String arch = System.getProperty("os.arch").toLowerCase();
        if (!os.contains("win")) {
            throw new UnsupportedOperationException("Unsupported operating system: " + os);
        }
        if (!arch.equals("amd64") && !arch.equals("x86_64")) {
            throw new UnsupportedOperationException("Unsupported architecture: " + arch);
        }
    }
}
