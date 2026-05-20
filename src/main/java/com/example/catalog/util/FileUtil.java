package com.example.ainative.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class FileUtil {

    public static void writeFile(String path, String content) throws Exception {

        Path filePath = Paths.get(path);

        Files.createDirectories(filePath.getParent());

        Files.writeString(filePath, content);
    }
}
