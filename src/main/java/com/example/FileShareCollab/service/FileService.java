package com.example.FileShareCollab.service;

import com.example.FileShareCollab.dto.fileDto.*;
import com.example.FileShareCollab.dto.storageDto.StorageResult;
import com.example.FileShareCollab.entity.FileMetaData;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.ActivityTypes;
import com.example.FileShareCollab.enums.FileStatus;
import com.example.FileShareCollab.enums.Permission;
import com.example.FileShareCollab.enums.ResourceType;
import com.example.FileShareCollab.exception.AccessDeniedException;
import com.example.FileShareCollab.exception.ResourceNotFoundException;
import com.example.FileShareCollab.exception.StorageLimitExceedException;
import com.example.FileShareCollab.repository.FileRepository;

import com.example.FileShareCollab.repository.FolderRepository;
import com.example.FileShareCollab.service.cloudinary.CloudinaryStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final UserService userService;
    private final FolderRepository folderRepository;
    private final ActivityLogService activityLogService;
    private final CloudinaryStorageService storageService;
    private final AccessService accessService;
    private final StorageQuotaService storageQuotaService;

    public FileResponseDto createFile(FileRequestDto request) {
        User user = userService.getCurrentUser();

        Folder folder = folderRepository.findById(request.getFolderId())
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if(!folder.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Access Denied");
        }

        FileMetaData file = FileMetaData.builder()
                .fileName(request.getFileName())
                .contentType(request.getContentType())
                .size(request.getSize())
                .folder(folder)
                .owner(user)
                .status(FileStatus.ACTIVE)
                .createdAt(Instant.now())
                .build();

        fileRepository.save(file);

        activityLogService.logActivity(
                user,
                file.getId(),
                file.getFileName(),
                ResourceType.FILE,
                ActivityTypes.FILE_CREATED,
                file.getCreatedAt()
        );

        return FileResponseDto.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .size(file.getSize())
                .contentType(file.getContentType())
                .folderId(folder.getId())
                .build();
    }

    public FileResponseDto uploadFile(MultipartFile file, UUID folderId) throws IOException, StorageLimitExceedException {
        User user = userService.getCurrentUser();

        storageQuotaService.validateStorage(user, file.getSize());

        Folder folder;

        if(folderId != null) {
            folder = folderRepository.findById(folderId)
                    .orElseThrow(() -> new RuntimeException("Folder not found"));
        } else {
            folder = folderRepository.findByOwnerIdAndIsRootTrue(user.getId())
                    .orElseThrow(() -> new RuntimeException("Root folder not found"));
        }

        StorageResult result = storageService.uploadFile(
                file,
                folder,
                user
        );

        FileMetaData metaData = FileMetaData.builder()
                .fileName(file.getOriginalFilename())
                .size(file.getSize())
                .contentType(file.getContentType())
                .fileUrl(result.getFileUrl())
                .storageKey(result.getStorageKey())
                .folder(folder)
                .owner(user)
                .createdAt(Instant.now())
                .build();

        FileMetaData saved = fileRepository.save(metaData);

        activityLogService.logActivity(
                user,
                metaData.getId(),
                metaData.getFileName(),
                ResourceType.FILE,
                ActivityTypes.FILE_CREATED,
                metaData.getCreatedAt()
        );

        storageQuotaService.increaseStorage(user, file.getSize());

        return FileResponseDto.builder()
                .id(saved.getId())
                .fileName(saved.getFileName())
                .contentType(saved.getContentType())
                .size(saved.getSize())
                .folderId(saved.getFolder().getId())
                .build();
    }

    public List<FileResponseDto> getFilesByFolderId(UUID id) {
        User user = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        if(!folder.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Folder not found");
        }

        List<FileMetaData> files = fileRepository.findByFolderId(id);

        return files.stream()
                .map(file -> FileResponseDto.builder()
                        .id(file.getId())
                        .fileName(file.getFileName())
                        .fileUrl(file.getFileUrl())
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .folderId(file.getFolder().getId())
                        .build()).toList();
    }

    public PageResponseDto<FileResponseDto> getFilesByFolderId(UUID id, int page, int size) {
        User currentUser = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!accessService.hasFolderAccess(currentUser, folder, Permission.VIEW)) {
            throw new AccessDeniedException("No VIEW access");
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<FileMetaData> filePage = fileRepository.findByFolderId(id, pageable);

        List<FileResponseDto> files = filePage.getContent().stream()
                .map(file -> FileResponseDto.builder()
                        .id(file.getId())
                        .fileName(file.getFileName())
                        .size(file.getSize())
                        .contentType(file.getContentType())
                        .folderId(file.getFolder().getId())
                        .fileUrl(file.getFileUrl())
                        .build()).toList();

        return PageResponseDto.<FileResponseDto>builder()
                .content(files)
                .page(filePage.getNumber())
                .size(filePage.getSize())
                .totalElements(filePage.getTotalElements())
                .totalPages(filePage.getTotalPages())
                .last(filePage.isLast())
                .build();

    }

    public FileResponseDto getFilesById(UUID id) {
        User user = userService.getCurrentUser();

        FileMetaData file = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (!file.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Access Denied");
        }

        if(!accessService.hasFileAccess(user, file, Permission.VIEW)) {
            throw new RuntimeException("No VIEW access");
        }

        storageService.getFileByUrl(file.getStorageKey());

        return FileResponseDto.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .fileUrl(file.getFileUrl())
                .contentType(file.getContentType())
                .size(file.getSize())
                .folderId(file.getFolder().getId())
                .build();
    }

    public List<FileSearchResponseDto> searchByFileName(String fileName) {
        User currentUser = userService.getCurrentUser();

        List<FileMetaData> files = fileRepository.findByFileNameContainingIgnoreCaseAndOwnerId(fileName, currentUser.getId());

        return files.stream().map(
                file -> FileSearchResponseDto.builder()
                        .id(file.getId())
                        .name(file.getFileName())
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .build()
        ).toList();
    }

    public FileResponseDto renameFile(RenameFileRequestDto newFileName, UUID id) {
        User user = userService.getCurrentUser();

        FileMetaData file = fileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("File not found"));

        if(!file.getOwner().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }

        file.setFileName(newFileName.getFileName());

        fileRepository.save(file);

        activityLogService.logActivity(
                user,
                file.getId(),
                file.getFileName(),
                ResourceType.FILE,
                ActivityTypes.FILE_RENAMED,
                file.getCreatedAt()
        );

        return FileResponseDto.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .contentType(file.getContentType())
                .size(file.getSize())
                .folderId(file.getFolder().getId())
                .build();

    }

    public DownloadFileDto downloadFile(UUID fileId) {
        User currentUser = userService.getCurrentUser();

        FileMetaData file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if(!accessService.hasFileAccess(currentUser, file, Permission.VIEW)) {
            throw new RuntimeException("No VIEW access");
        }

        return DownloadFileDto.builder()
                .fileName(file.getFileName())
                .fileUrl(file.getFileUrl())
                .build();

    }

    public void deleteFile(UUID id) {
        User user = userService.getCurrentUser();

        FileMetaData file = fileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if(!file.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        long fileSize = file.getSize();

        storageService.deleteFile(file.getStorageKey());

        fileRepository.deleteById(id);

        storageQuotaService.decreaseStorage(user, fileSize);

        activityLogService.logActivity(
                user,
                file.getId(),
                file.getFileName(),
                ResourceType.FILE,
                ActivityTypes.FILE_DELETED,
                file.getCreatedAt()
        );

    }
}
