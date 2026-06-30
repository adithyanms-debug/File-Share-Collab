package com.example.FileShareCollab.service;

import com.example.FileShareCollab.dto.logDto.ActivityLogResponseDto;
import com.example.FileShareCollab.entity.ActivityLog;
import com.example.FileShareCollab.entity.User;
import com.example.FileShareCollab.enums.ActivityTypes;
import com.example.FileShareCollab.enums.ResourceType;
import com.example.FileShareCollab.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final UserService userService;

    public void logActivity(
            User user,
            UUID resourceId,
            String resourceName,
            ResourceType resourceType,
            ActivityTypes action,
            Instant createdAt
    ) {
        ActivityLog activityLog = ActivityLog.builder()
                .user(user)
                .resourceId(resourceId)
                .resourceName(resourceName)
                .resourceType(resourceType)
                .action(action)
                .createdAt(createdAt)
                .build();

        activityLogRepository.save(activityLog);
    }

    public List<ActivityLogResponseDto> getMyActivities() {
        User currentUser = userService.getCurrentUser();

        List<ActivityLog> logs = activityLogRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());

        return logs.stream()
                .map(log -> ActivityLogResponseDto.builder()
                        .id(log.getId())
                        .resourceId(log.getResourceId())
                        .resourceName(log.getResourceName())
                        .resourceType(log.getResourceType())
                        .action(log.getAction())
                        .createdAt(log.getCreatedAt())
                        .build()).toList();
    }
}
