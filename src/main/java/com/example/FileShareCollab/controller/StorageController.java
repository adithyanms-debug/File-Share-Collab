package com.example.FileShareCollab.controller;

import com.example.FileShareCollab.dto.storageDto.StorageResponseDto;
import com.example.FileShareCollab.service.StorageQuotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/storage")
public class StorageController {
    private final StorageQuotaService storageQuotaService;

    @GetMapping
    public ResponseEntity<StorageResponseDto> getStorageDetails() {
        return ResponseEntity.ok(storageQuotaService.getStorageInfo());
    }
}
