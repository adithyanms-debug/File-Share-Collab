package com.example.FileShareCollab.controller;

import com.example.FileShareCollab.dto.logDto.ActivityLogResponseDto;
import com.example.FileShareCollab.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/log")
public class ActivityLogController {
    private final ActivityLogService activityLogService;

    @GetMapping("/me")
    public ResponseEntity<List<ActivityLogResponseDto>> getLogs() {
        return ResponseEntity.ok(activityLogService.getMyActivities());
    }
}
