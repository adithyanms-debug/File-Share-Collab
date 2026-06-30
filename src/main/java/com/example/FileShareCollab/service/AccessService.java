package com.example.FileShareCollab.service;

import com.example.FileShareCollab.entity.FileMetaData;
import com.example.FileShareCollab.entity.Folder;
import com.example.FileShareCollab.entity.SharePermission;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.Permission;
import com.example.FileShareCollab.enums.ResourceType;
import com.example.FileShareCollab.repository.SharePermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccessService {

    private final SharePermissionRepository sharePermissionRepository;

    public boolean hasFileAccess(User user, FileMetaData file, Permission requiredPermission) {
        if(file.getOwner().getId().equals(user.getId())) {
            return true;
        }

        Optional<SharePermission> permission = sharePermissionRepository.findByResourceIdAndResourceTypeAndSharedWithId(
                file.getId(),
                ResourceType.FILE,
                user.getId()
        );

        if(permission.isEmpty()) {
            return false;
        }

        Permission userPermission = permission.get().getPermission();

        if(requiredPermission == Permission.VIEW) {
            return true;
        }

        return userPermission == Permission.EDIT;

    }

    public boolean hasFolderAccess(User user, Folder folder, Permission requiredPermission) {
        if(folder.getOwner().getId().equals(user.getId())) {
            return true;
        }

        Optional<SharePermission> permission = sharePermissionRepository.findByResourceIdAndResourceTypeAndSharedWithId(
                folder.getId(),
                ResourceType.FOLDER,
                user.getId()
        );

        if(permission.isEmpty()) {
            return false;
        }

        Permission userPermission = permission.get().getPermission();

        if(requiredPermission == Permission.VIEW) {
            return true;
        }

        return userPermission == Permission.EDIT;
    }

}
