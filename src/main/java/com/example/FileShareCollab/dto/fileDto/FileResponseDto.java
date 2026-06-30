package com.example.FileShareCollab.dto.fileDto;

import com.example.FileShareCollab.entity.Folder;
import lombok.*;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class FileResponseDto {

    private UUID id;

    private String fileName;

    private Long size;

    private String contentType;

    private UUID folderId;

    private String fileUrl;
}
