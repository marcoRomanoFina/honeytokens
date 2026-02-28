package com.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileSaverTest {

    @TempDir
    Path tempDir;

    @Test
    void resolveOutputPath_usesConfiguredOutputDir() throws Exception {
        String prev = System.getProperty("honeytokens.output.dir");
        System.setProperty("honeytokens.output.dir", tempDir.toString());
        try {
            Path output = FileSaver.resolveOutputPath("test.txt");
            assertTrue(output.toFile().getParentFile().exists());
            assertEquals(tempDir.resolve("test.txt"), output);
        } finally {
            if (prev == null) {
                System.clearProperty("honeytokens.output.dir");
            } else {
                System.setProperty("honeytokens.output.dir", prev);
            }
        }
    }
}
