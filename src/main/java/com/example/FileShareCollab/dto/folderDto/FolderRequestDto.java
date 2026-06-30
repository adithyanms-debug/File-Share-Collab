package com.example.FileShareCollab.dto.folderDto;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FolderRequestDto {
    private String name;
    private UUID parentFolderId;
}
