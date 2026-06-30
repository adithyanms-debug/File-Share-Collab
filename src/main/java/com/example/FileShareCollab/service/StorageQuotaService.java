package com.example.FileShareCollab.service;

import com.example.FileShareCollab.dto.storageDto.StorageResponseDto;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.exception.StorageLimitExceedException;
import com.example.FileShareCollab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StorageQuotaService {

    private final UserService userService;
    private final UserRepository userRepository;

    public void validateStorage(User user, long newFileSize) throws StorageLimitExceedException{
        User currentUser = userService.getCurrentUser();

        long storageUsed = user.getStorageUsed();
        long storageLimit = user.getStorageQuota();

        if(storageUsed + newFileSize > storageLimit) {
            throw new StorageLimitExceedException("Storage limit exceeded");
        }
    }

    public void increaseStorage(User user, long fileSize) {
        user.setStorageUsed(user.getStorageUsed() + fileSize);

        userRepository.save(user);
    }

    public void decreaseStorage(User user, long fileSize) {
        long updatedStorage = user.getStorageUsed() - fileSize;

        if (updatedStorage < 0) {
            updatedStorage = 0;
        }

        user.setStorageUsed(updatedStorage);

        userRepository.save(user);
    }

    public StorageResponseDto getStorageInfo() {
        User currentUser = userService.getCurrentUser();

        long remainingStorage =
                currentUser.getStorageQuota() - currentUser.getStorageUsed();

        double usedPercentage =
                ((double) currentUser.getStorageUsed()
                        / currentUser.getStorageQuota()) * 100;

        return StorageResponseDto.builder()
                .storageUsed(currentUser.getStorageUsed())
                .storageLimit(currentUser.getStorageQuota())
                .remainingStorage(remainingStorage)
                .usedPercentage(usedPercentage)
                .build();


    }

}
