package com.example.FileShareCollab.dto.shareDto;

import com.example.FileShareCollab.enums.Permission;
import com.example.FileShareCollab.enums.ResourceType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@Builder
@NoArgsConstructor
@Data
public class ShareResponseDto {
    private UUID id;

    private UUID resourceId;

    @Enumerated(EnumType.STRING)
    private ResourceType resourceType;

    private String sharedByEmail;

    private String sharedWithEmail;

    @Enumerated(EnumType.STRING)
    private Permission permission;
}
