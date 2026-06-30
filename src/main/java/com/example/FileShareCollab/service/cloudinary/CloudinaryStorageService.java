package com.example.FileShareCollab.service.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.FileShareCollab.dto.storageDto.StorageResult;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.service.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryStorageService implements StorageService {

    private final Cloudinary cloudinary;

    @Override
    public StorageResult uploadFile(MultipartFile file, Folder folder, User user) throws IOException {

        String publicId = user.getId()
                + folder.getPath()
                + "/"
                +file.getOriginalFilename();

        Map<?, ?> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("public_id", publicId,
                                    "resource_type", "auto"
                )
        );

        return StorageResult.builder()
                .storageKey(result.get("public_id").toString())
                .fileUrl(result.get("secure_url").toString())
                .build();
    }

    @Override
    public String getFileByUrl(String storageKey) {

        return cloudinary.url()
                .secure(true)
                .generate(storageKey);
    }

    @Override
    public void deleteFile(String storageKey){

        try {
            cloudinary.uploader().destroy(
                    storageKey,
                    ObjectUtils.emptyMap()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete map");
        }
    }
}
