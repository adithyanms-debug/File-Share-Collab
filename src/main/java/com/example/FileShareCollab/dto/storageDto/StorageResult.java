package com.example.FileShareCollab.dto.storageDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class StorageResult {

    private String storageKey;

    private String fileUrl;
}
