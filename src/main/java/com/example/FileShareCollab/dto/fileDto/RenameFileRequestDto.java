package com.example.FileShareCollab.dto.fileDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class RenameFileRequestDto {
    private String fileName;
}
