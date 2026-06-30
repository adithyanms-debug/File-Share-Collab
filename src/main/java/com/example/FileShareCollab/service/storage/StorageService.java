package com.example.FileShareCollab.service.storage;

import com.example.FileShareCollab.dto.storageDto.StorageResult;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface StorageService {
    StorageResult uploadFile(MultipartFile file, Folder folder, User user) throws IOException;

    String getFileByUrl(String storageKey);

    void deleteFile(String storageKey) throws IOException;
}
