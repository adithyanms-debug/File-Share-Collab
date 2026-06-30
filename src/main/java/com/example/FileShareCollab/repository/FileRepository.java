package com.example.FileShareCollab.repository;

import com.example.FileShareCollab.entity.FileMetaData;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

public interface FileRepository extends JpaRepository<FileMetaData, UUID> {

    List<FileMetaData> findByFolderId(UUID id);

    Page<FileMetaData> findByFolderId(UUID id, Pageable pageable);

    List<FileMetaData> findByFileNameContainingIgnoreCaseAndOwnerId(String fileName, UUID ownerId);
}
