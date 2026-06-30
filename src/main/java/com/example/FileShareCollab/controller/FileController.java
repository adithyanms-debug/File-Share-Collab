package com.example.FileShareCollab.controller;

import com.example.FileShareCollab.dto.fileDto.*;
import com.example.FileShareCollab.exception.StorageLimitExceedException;
import com.example.FileShareCollab.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/files")
public class FileController {
    private final FileService fileService;

    @PostMapping
    public ResponseEntity<FileResponseDto> createFile(@RequestBody FileRequestDto requestDto) {
        return ResponseEntity.ok(fileService.createFile(requestDto));
    }

    @GetMapping("/filesByfolder/{id}")
    public ResponseEntity<PageResponseDto<FileResponseDto>> getFilesByFolder(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(fileService.getFilesByFolderId(id, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FileResponseDto> getFilesById(@PathVariable UUID id) {
        return ResponseEntity.ok(fileService.getFilesById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FileSearchResponseDto>> searchByFileName(@RequestParam String fileName) {
        return ResponseEntity.ok(fileService.searchByFileName(fileName));
    }

    @PutMapping("/{id}/rename")
    public ResponseEntity<FileResponseDto> renameFile(@RequestBody RenameFileRequestDto newName, @PathVariable UUID id) {
        return ResponseEntity.ok(fileService.renameFile(newName, id));
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable UUID id) {
        fileService.deleteFile(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("{fileId}/download")
    public ResponseEntity<DownloadFileDto> downloadFile(@PathVariable UUID fileId) {
        return ResponseEntity.ok(fileService.downloadFile(fileId));
    }

    @PostMapping("/upload")
    public ResponseEntity<FileResponseDto> uploadFile(
            @RequestParam MultipartFile file,
            @RequestParam(required = false) UUID folderId
    ) throws IOException, StorageLimitExceedException {
        return ResponseEntity.ok(fileService.uploadFile(file, folderId));
    }
}
