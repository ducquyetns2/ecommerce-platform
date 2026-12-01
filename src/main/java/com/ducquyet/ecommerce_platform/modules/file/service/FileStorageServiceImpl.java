package com.ducquyet.ecommerce_platform.modules.file.service;

import com.ducquyet.ecommerce_platform.common.error.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class FileStorageServiceImpl implements FileStorageService {
    private final Path rootLocation;
    private final List<String> ALLOWED_FILE_TYPES = List.of("image/jpg", "image/jpeg", "image/png", "image/webp");

    public FileStorageServiceImpl(@Value("${file.upload.storage.location}") String location) throws IOException {
        this.rootLocation = Paths.get(location);
        Files.createDirectories(rootLocation);
    }

    @Override
    public void validate(MultipartFile file) {
        if(file == null || file.isEmpty()) {
            throw new ResourceNotFoundException("File cannot be empty");
        }
    }

    @Override
    public boolean existFileName(String fileName) {
        return false;
    }

    @Override
    public void store(MultipartFile file) {

    }

    @Override
    public Path load(String fileName) {
        return null;
    }

    @Override
    public byte[] loadAsBytes(String fileName) {
        return new byte[0];
    }

    @Override
    public Resource loadAsResource(String filename) {
        return null;
    }

    @Override
    public void delete(String fileName) {

    }
}
