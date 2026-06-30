package com.example.FileShareCollab.dto.fileDto;

import lombok.*;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class FileRequestDto {

    private String fileName;

    private Long size;

    private String contentType;

    private UUID folderId;
}
