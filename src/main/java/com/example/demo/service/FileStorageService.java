package com.example.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {
    private final String uploadDir = "uploads/";

    public String storeFile(MultipartFile file , String folder){
        try{
            if( file == null || file.isEmpty()){
                return null;
            }

            //Create directory
            Path folderPath = Paths.get(uploadDir, folder);
            if(!Files.exists(folderPath)){
                Files.createDirectories(folderPath);
            }
            //Generate filename
            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = folderPath.resolve(filename);

            //Save file
            Files.copy(file.getInputStream(), filePath);

            return "/uploads/" + folder + "/" + filename;
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
    }

    public void deleteFile(String fileUrl){
        try {
            if(fileUrl != null && fileUrl.startsWith("/uploads/")){
                String filePath = fileUrl.substring("/uploads/".length());
                Path path = Paths.get(uploadDir, filePath);
                Files.deleteIfExists(path);
            }
        }catch (Exception e){
            System.err.println("Failed to delete file: " + e.getMessage());
        }
    }
}
