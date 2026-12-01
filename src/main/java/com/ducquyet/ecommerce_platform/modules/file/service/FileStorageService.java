package com.ducquyet.ecommerce_platform.modules.file.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface FileStorageService {
    void validate(MultipartFile file);
    boolean existFileName(String fileName);
    void store(MultipartFile file);
    Path load(String fileName);
    byte[] loadAsBytes(String fileName);
    Resource loadAsResource(String filename);
    void delete(String fileName);
}
