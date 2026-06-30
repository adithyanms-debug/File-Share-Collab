package com.example.FileShareCollab.dto.userDto;

import com.example.FileShareCollab.enums.UserRole;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private UUID id;
    private String username;
    private String email;
    @Enumerated(EnumType.STRING)
    private UserRole role;
    private Long storageUsed;
    private Long StorageQuota;
}
