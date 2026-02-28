package com.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class FileSaver {
    
    public static Path resolveOutputPath(String fileName) throws IOException {
        
        String outputDir = Stream.of(
                    System.getenv("HONEYTOKENS_OUTPUT_DIR"),
                    System.getProperty("honeytokens.output.dir"),
                    "files" 
                )
                .filter(dir -> dir != null && !dir.isBlank())
                .findFirst()
                .orElse("files"); 

        Path carpeta = Path.of(outputDir);
        
        if (!Files.exists(carpeta)) {
            Files.createDirectories(carpeta);
        }

        return carpeta.resolve(fileName);
    }
}