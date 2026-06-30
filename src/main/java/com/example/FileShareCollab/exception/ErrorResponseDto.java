package com.example.FileShareCollab.exception;

import lombok.Builder;

import java.time.Instant;

@Builder
public class ErrorResponseDto {
    private int  status;

    private String error;

    private String message;

    private Instant timeStamp;
}
