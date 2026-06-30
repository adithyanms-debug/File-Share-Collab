package com.example.FileShareCollab.dto.storageDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class StorageResponseDto {

    private Long storageUsed;

    private Long storageLimit;

    private Long remainingStorage;

    private double usedPercentage;
}
