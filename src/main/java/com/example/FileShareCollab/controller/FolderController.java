package com.example.FileShareCollab.controller;

import com.example.FileShareCollab.dto.fileDto.FileResponseDto;
import com.example.FileShareCollab.dto.folderDto.FolderRequestDto;
import com.example.FileShareCollab.dto.folderDto.FolderResponseDto;
import com.example.FileShareCollab.dto.folderDto.FolderSearchResponseDto;
import com.example.FileShareCollab.dto.folderDto.RenameFolderRequestDto;
import com.example.FileShareCollab.service.FolderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/folder")
public class FolderController {

    private final FolderService folderService;

    @PostMapping("/create-folder")
    public ResponseEntity<FolderResponseDto> createFolder(@RequestBody FolderRequestDto request) {
        return ResponseEntity.ok(folderService.createFolder(request));
    }

    @GetMapping("/root")
    public ResponseEntity<FolderResponseDto> getRootFolder() {
        return ResponseEntity.ok(folderService.getFolderRoot());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FolderResponseDto> getFolderById(@PathVariable UUID id) {
        return ResponseEntity.ok(folderService.getFolderById(id));
    }

    @GetMapping("/{id}/child")
    public ResponseEntity<List<FolderResponseDto>> getChildFolders(@PathVariable UUID id) {
        return ResponseEntity.ok(folderService.getChildFolders(id));
    }

    @GetMapping("/{id}/breadcrumbs")
    public ResponseEntity<List<FolderResponseDto>> getBreadCrumbs(@PathVariable UUID id) {
        return ResponseEntity.ok(folderService.getBreadCrumbs(id));
    }

    @PutMapping("/{id}/rename")
    public ResponseEntity<FolderResponseDto> renameFolder(@RequestBody RenameFolderRequestDto name, @PathVariable UUID id) {
        return ResponseEntity.ok(folderService.renameFolder(name, id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<FolderSearchResponseDto>> searchByFolderName(@RequestParam String folderName) {
        return ResponseEntity.ok(folderService.searchByFolderName(folderName));
    }

    @GetMapping("/{folderId}/download")
    public ResponseEntity<List<FileResponseDto>> downloadFolder(@PathVariable UUID folderId) {
        return ResponseEntity.ok(folderService.downloadFolder(folderId));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteFolder(@PathVariable UUID id) {
        folderService.deleteFolder(id);

        return ResponseEntity.noContent().build();
    }
}
