package com.example.FileShareCollab.service;

import com.example.FileShareCollab.dto.shareDto.ShareRequestDto;
import com.example.FileShareCollab.dto.shareDto.ShareResponseDto;
import com.example.FileShareCollab.entity.FileMetaData;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.SharePermission;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.ActivityTypes;
import com.example.FileShareCollab.enums.ResourceType;
import com.example.FileShareCollab.exception.AccessDeniedException;
import com.example.FileShareCollab.exception.AlreadySharedException;
import com.example.FileShareCollab.exception.ResourceNotFoundException;
import com.example.FileShareCollab.repository.FileRepository;
import com.example.FileShareCollab.repository.FolderRepository;
import com.example.FileShareCollab.repository.SharePermissionRepository;
import com.example.FileShareCollab.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SharePermissionService {

    private final SharePermissionRepository sharePermissionRepository;
    private final UserService userService;
    private final FolderRepository folderRepository;
    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public ShareResponseDto shareResource(ShareRequestDto request) {

        User currentUser = userService.getCurrentUser();

        if(request.getResourceType() == ResourceType.FOLDER) {
            Folder folder = folderRepository.findById(request.getResourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Folder not found"));

            if(!folder.getOwner().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Access denied");
            }
        } else if(request.getResourceType() == ResourceType.FILE) {
            FileMetaData file = fileRepository.findById(request.getResourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("File not found"));

            if(!file.getOwner().getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Access denied");
            }
        }

        User recipient = userRepository.findByEmail(request.getSharedWithEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient user is not found"));

        boolean alreadyShared = sharePermissionRepository.existsByResourceIdAndSharedWithId(
                request.getResourceId(), recipient.getId()
        );

        if(alreadyShared) {
            throw new AlreadySharedException("Already shared");
        }

        SharePermission sharePermission = SharePermission.builder()
                .resourceId(request.getResourceId())
                .resourceType(request.getResourceType())
                .sharedBy(currentUser)
                .sharedWith(recipient)
                .permission(request.getPermission())
                .sharedAt(Instant.now())
                .createdAt(Instant.now())
                .build();

        SharePermission saved = sharePermissionRepository.save(sharePermission);

        activityLogService.logActivity(
                currentUser,
                saved.getResourceId(),
                "Shared Resource",
                saved.getResourceType(),
                ActivityTypes.RESOURCE_SHARED,
                sharePermission.getCreatedAt()
        );

        return ShareResponseDto.builder()
                .id(saved.getId())
                .resourceId(saved.getResourceId())
                .resourceType(saved.getResourceType())
                .sharedWithEmail(saved.getSharedWith().getEmail())
                .permission(saved.getPermission())
                .build();

    }

    public List<ShareResponseDto> getSharedByMe() {
        User currentUser = userService.getCurrentUser();

        List<SharePermission> sharedByMe = sharePermissionRepository.findBySharedById(currentUser.getId());

        return sharedByMe.stream()
                .map(s -> ShareResponseDto.builder()
                        .id(s.getId())
                        .resourceId(s.getResourceId())
                        .resourceType(s.getResourceType())
                        .sharedByEmail(s.getSharedBy().getEmail())
                        .sharedWithEmail(s.getSharedWith().getEmail())
                        .permission(s.getPermission())
                        .build()).toList();
    }

    public List<ShareResponseDto> getShareWithMe() {
        User currentUser = userService.getCurrentUser();

        List<SharePermission> sharedWithMe = sharePermissionRepository.findBySharedWithId(currentUser.getId());

        return sharedWithMe.stream()
                .map(s -> ShareResponseDto.builder()
                        .id(s.getId())
                        .resourceType(s.getResourceType())
                        .resourceId(s.getResourceId())
                        .sharedByEmail(s.getSharedBy().getEmail())
                        .sharedWithEmail(s.getSharedWith().getEmail())
                        .permission(s.getPermission())
                        .build()).toList();
    }

    public void revokeAccess(UUID id) {
        User currentUser = userService.getCurrentUser();

        SharePermission share = sharePermissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Share access not found"));

        if(!share.getSharedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Access denied");
        }

        activityLogService.logActivity(
                currentUser,
                share.getResourceId(),
                "Shared Resource",
                share.getResourceType(),
                ActivityTypes.SHARE_REVOKED,
                share.getCreatedAt()
        );

        sharePermissionRepository.delete(share);
    }
}
