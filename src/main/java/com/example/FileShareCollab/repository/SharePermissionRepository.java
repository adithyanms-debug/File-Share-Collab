package com.example.FileShareCollab.repository;

import com.example.FileShareCollab.entity.SharePermission;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SharePermissionRepository extends JpaRepository<SharePermission, UUID> {

    List<SharePermission> findBySharedWithId(UUID id);

    List<SharePermission> findBySharedById(UUID id);

    boolean existsByResourceIdAndSharedWithId(UUID resourceId, UUID userId);

    Optional<SharePermission> findByResourceIdAndResourceTypeAndSharedWithId(UUID resourceId, ResourceType resourceType, UUID userId);
}
