package com.example.FileShareCollab.dto.fileDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileSearchResponseDto {

    private UUID id;

    private String name;

    private String contentType;

    private Long size;
}
