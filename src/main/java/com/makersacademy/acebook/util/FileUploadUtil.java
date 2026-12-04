package com.makersacademy.acebook.util;
import java.io.*;
import java.nio.file.*;

import org.springframework.web.multipart.MultipartFile;


public class FileUploadUtil {
    public static void saveFile(String uploadDir, String fileName,
                                MultipartFile multipartFile) throws IOException {
        // Convert the folder name into a path Java can use
        Path uploadPath = Paths.get(uploadDir);
        // Create the upload folder and any missing parent folders.
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        // Open the uploaded file for reading. Java closes the stream automatically.
        try (InputStream inputStream = multipartFile.getInputStream()) {
            // Join the upload folder and filename to get the destination on your local machine.
            Path filePath = uploadPath.resolve(fileName);
            // Save the uploaded photo to filePath. If a file with the same name
            // already exists in that folder, overwrite it with the new upload.
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ioe) {
            // Add the filename to the error while preserving the original cause.
            throw new IOException("Could not save image file: " + fileName, ioe);
        }
    }

    public static void saveFile(String uploadDir, String fileName, byte[] fileContent) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, fileContent);
    }
}
