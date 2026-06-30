package com.example.FileShareCollab.dto.logDto;

import com.example.FileShareCollab.enums.ActivityTypes;
import com.example.FileShareCollab.enums.ResourceType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ActivityLogResponseDto {
    private UUID id;

    private UUID resourceId;

    private String resourceName;

    @Enumerated(EnumType.STRING)
    private ResourceType resourceType;

    @Enumerated(EnumType.STRING)
    private ActivityTypes action;

    private Instant createdAt;
}
