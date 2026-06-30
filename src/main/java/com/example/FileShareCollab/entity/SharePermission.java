package com.example.FileShareCollab.entity;

import com.example.FileShareCollab.enums.Permission;
import com.example.FileShareCollab.enums.ResourceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class SharePermission {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID resourceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceType resourceType;

    @ManyToOne
    @JoinColumn(name = "share_by")
    private User sharedBy;

    @ManyToOne
    @JoinColumn(name = "share_with")
    private User sharedWith;

    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private Permission permission;

    private Instant sharedAt;
}
