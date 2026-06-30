package com.example.FileShareCollab.dto.fileDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DownloadFileDto {

    private String fileName;

    private String fileUrl;
}
