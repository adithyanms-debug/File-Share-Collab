package com.example.FileShareCollab.repository;

import com.example.FileShareCollab.entity.Folder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FolderRepository extends JpaRepository<Folder, UUID> {

    List<Folder> findByParentFolderId(UUID folderId);

    Optional<Folder> findByOwnerIdAndIsRootTrue(UUID ownerId);

    List<Folder> findByPathStartingWith(String path);

    List<Folder> findByNameContainingIgnoreCaseAndOwnerId(String folderName, UUID ownerId);
}
