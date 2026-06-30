package com.example.FileShareCollab.controller;

import com.example.FileShareCollab.dto.shareDto.ShareRequestDto;
import com.example.FileShareCollab.dto.shareDto.ShareResponseDto;
import com.example.FileShareCollab.service.SharePermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/share")
public class ShareController {
    private final SharePermissionService sharePermissionService;

    @PostMapping
    public ResponseEntity<ShareResponseDto> shareResource(@RequestBody ShareRequestDto request) {
        return ResponseEntity.ok(sharePermissionService.shareResource(request));
    }

    @GetMapping("/withMe")
    public ResponseEntity<List<ShareResponseDto>> getSharedWithMe() {
        return ResponseEntity.ok(sharePermissionService.getShareWithMe());
    }

    @GetMapping("/byMe")
    public ResponseEntity<List<ShareResponseDto>> getSharedByMe() {
        return ResponseEntity.ok(sharePermissionService.getSharedByMe());
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<Void> revokeShare(@PathVariable UUID id) {
        sharePermissionService.revokeAccess(id);

        return ResponseEntity.noContent().build();
    }
}
