package com.voicerecognition.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class AudioStorageService {
    
    private static final Logger logger = LoggerFactory.getLogger(AudioStorageService.class);
    
    @Value("${audio.storage.path:./uploads/audio/}")
    private String storagePath;
    
    public String saveAudio(MultipartFile file) throws IOException {
        // Create storage directory if not exists
        Path storageDir = Paths.get(storagePath);
        if (!Files.exists(storageDir)) {
            Files.createDirectories(storageDir);
        }
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String newFilename = timestamp + "_" + uuid + extension;
        
        // Save file
        Path filePath = storageDir.resolve(newFilename);
        Files.copy(file.getInputStream(), filePath);
        
        logger.info("Audio file saved: {}", filePath);
        return newFilename;
    }
    
    public boolean deleteAudio(String filename) {
        try {
            Path filePath = Paths.get(storagePath).resolve(filename);
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            logger.error("Failed to delete audio file: {}", filename, e);
            return false;
        }
    }
    
    public Path getAudioPath(String filename) {
        return Paths.get(storagePath).resolve(filename);
    }
}