package com.example.FileShareCollab.service;

import com.example.FileShareCollab.dto.fileDto.FileResponseDto;
import com.example.FileShareCollab.dto.folderDto.*;
import com.example.FileShareCollab.entity.FileMetaData;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.ActivityTypes;
import com.example.FileShareCollab.enums.Permission;
import com.example.FileShareCollab.enums.ResourceType;
import com.example.FileShareCollab.exception.AccessDeniedException;
import com.example.FileShareCollab.exception.ResourceNotFoundException;
import com.example.FileShareCollab.repository.FileRepository;
import com.example.FileShareCollab.repository.FolderRepository;
import com.example.FileShareCollab.service.cloudinary.CloudinaryStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FolderService {

    private final UserService userService;
    private final FolderRepository folderRepository;
    private final ActivityLogService activityLogService;
    private final AccessService accessService;
    private final FileRepository fileRepository;
    private final CloudinaryStorageService storageService;
    private final StorageQuotaService storageQuotaService;

    public FolderResponseDto createFolder(FolderRequestDto folderRequest) {
        User user = userService.getCurrentUser();

        Folder parentFolder = folderRepository.findById(folderRequest.getParentFolderId())
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!parentFolder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        String path = parentFolder.getPath() + "/" + folderRequest.getName();

        Folder folder = Folder.builder()
                .name(folderRequest.getName())
                .path(path)
                .parentFolder(parentFolder)
                .owner(user)
                .isRoot(false)
                .createdAt(Instant.now())
                .build();

        folderRepository.save(folder);

        activityLogService.logActivity(
                user,
                folder.getId(),
                folder.getName(),
                ResourceType.FOLDER,
                ActivityTypes.FOLDER_CREATED,
                folder.getCreatedAt()
        );

        return FolderResponseDto.builder()
                .id(folder.getId())
                .name(folder.getName())
                .path(folder.getPath())
                .build();
    }

    public FolderResponseDto getFolderRoot() {
        User user = userService.getCurrentUser();

        Folder rootFolder = folderRepository.findByOwnerIdAndIsRootTrue(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if(!rootFolder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access Denied");
        }

        return FolderResponseDto.builder()
                .id(rootFolder.getId())
                .name(rootFolder.getName())
                .path(rootFolder.getPath())
                .build();
    }

    public FolderResponseDto getFolderById(UUID id) {
        User currentUser = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!folder.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        if(!accessService.hasFolderAccess(currentUser, folder, Permission.VIEW)) {
            throw new RuntimeException("No VIEW access");
        }

        return FolderResponseDto.builder()
                .id(folder.getId())
                .name(folder.getName())
                .path(folder.getPath())
                .build();
    }

    public List<FolderResponseDto> getChildFolders(UUID id) {
        User currentUser = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!folder.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        List<Folder> childFolders = folderRepository.findByParentFolderId(id);

        return childFolders.stream()
                .map(folders -> FolderResponseDto.builder()
                        .id(folders.getId())
                        .name(folders.getName())
                        .path(folders.getPath())
                        .build()
                ).toList();

    }

    public List<FolderResponseDto> getBreadCrumbs(UUID id) {
        User user = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        List<Folder> path = new ArrayList<>();

        Folder current = folder;

        while (current != null) {
            path.add(current);
            current = current.getParentFolder();
        }

        Collections.reverse(path);

        return path.stream()
                .map(folders -> FolderResponseDto.builder()
                        .id(folders.getId())
                        .name(folders.getName())
                        .path(folders.getPath())
                        .build()).toList();

    }

    @Transactional
    public FolderResponseDto renameFolder(RenameFolderRequestDto request, UUID id) {
        User user = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        if(folder.getIsRoot()) {
            throw new ResourceNotFoundException("root folder cannot be renamed");
        }

        String oldPath = folder.getPath();

        Folder parent = folder.getParentFolder();

        String newPath = parent.getPath() + "/" + request.getName();

        folder.setName(request.getName());
        folder.setPath(newPath);

        List<Folder> descendants = folderRepository.findByPathStartingWith(oldPath + "/");

        for (Folder descendant: descendants) {
            String updatedPath =
                    descendant.getPath()
                            .replace(oldPath, newPath);

            descendant.setPath(updatedPath);
        }

        folderRepository.save(folder);
        folderRepository.saveAll(descendants);

        activityLogService.logActivity(
                user,
                folder.getId(),
                folder.getName(),
                ResourceType.FOLDER,
                ActivityTypes.FOLDER_RENAMED,
                folder.getCreatedAt()
        );

        return FolderResponseDto.builder()
                .id(folder.getId())
                .name(folder.getName())
                .path(folder.getPath())
                .build();
    }

    public List<FolderSearchResponseDto> searchByFolderName(String folderName) {

        User currentUser = userService.getCurrentUser();

        List<Folder> folders = folderRepository.findByNameContainingIgnoreCaseAndOwnerId(folderName, currentUser.getId());

        for(Folder folder : folders) {
            if(!folder.getOwner().getId().equals(currentUser.getId())) {
                throw new  AccessDeniedException("Access denied");
            }
        }

        return folders.stream().map(
                folder -> FolderSearchResponseDto.builder()
                        .id(folder.getId())
                        .name(folder.getName())
                        .path(folder.getPath())
                        .build()
        ).toList();
    }

    public List<FileResponseDto> downloadFolder(UUID folderId) {
        User currentUser = userService.getCurrentUser();

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!accessService.hasFolderAccess(currentUser, folder, Permission.VIEW)) {
            throw new AccessDeniedException("No VIEW access");
        }

        List<FileMetaData> files = fileRepository.findByFolderId(folderId);

        return files.stream().map(
                file -> FileResponseDto.builder()
                        .id(file.getId())
                        .fileName(file.getFileName())
                        .fileUrl(file.getFileUrl())
                        .contentType(file.getContentType())
                        .size(file.getSize())
                        .folderId(folder.getId())
                        .build()
        ).toList();
    }

    public void deleteFolder(UUID id) {
        User user = userService.getCurrentUser();

        Folder folder = folderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

        if(!folder.getOwner().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        if(folder.getIsRoot()) {
            throw new ResourceNotFoundException("Root folder cannot be deleted");
        }

        deleteFolderRecursively(folder);

        activityLogService.logActivity(
                user,
                folder.getId(),
                folder.getName(),
                ResourceType.FOLDER,
                ActivityTypes.FOLDER_DELETED,
                folder.getCreatedAt()
        );
    }

    private void deleteFolderRecursively(Folder folder) {
        List<FileMetaData> files = fileRepository.findByFolderId(folder.getId());

        for(FileMetaData file : files) {
            storageService.deleteFile(file.getStorageKey());
            storageQuotaService.decreaseStorage(file.getOwner(), file.getSize());
        }

        List<Folder> childFolders = folderRepository.findByParentFolderId(folder.getId());

        for(Folder child : childFolders) {
            deleteFolderRecursively(child);
        }

        folderRepository.delete(folder);

    }

}
