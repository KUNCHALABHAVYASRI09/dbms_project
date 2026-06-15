package com.configui.backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

public class DashboardDtos {

    @Data @Builder
    public static class DashboardResponse {
        private List<ApplicationDto> applications;
        private List<ProfileDto>     profiles;
        private List<SettingValueDto> settings;
        private List<AuditLogDto>    auditLogs;
        private MetricsDto           metrics;
    }

    @Data @Builder
    public static class ApplicationDto {
        private Long   applicationId;
        private String appCode;
        private String appName;
        private String ownerName;
        private String description;
        private LocalDateTime createdAt;
    }

    @Data @Builder
    public static class ProfileDto {
        private Long   profileId;
        private String profileName;
        private String appCode;
        private String appName;
        private String environmentCode;
        private String environmentName;
        private String riskLevel;
        private String status;
        private LocalDateTime createdAt;
    }

    @Data @Builder
    public static class SettingValueDto {
        private Long   valueId;
        private String settingKey;
        private String displayName;
        private String dataType;
        private String categoryName;
        private String appCode;
        private String environmentCode;
        private String profileName;
        private String settingValue;
        private Boolean isEncrypted;
        private String updatedByName;
        private LocalDateTime updatedAt;
    }

    @Data @Builder
    public static class AuditLogDto {
        private Long   auditId;
        private String actorName;
        private String actorEmail;
        private String actionType;
        private String entityName;
        private Long   entityId;
        private String oldValue;
        private String newValue;
        private String sourceIp;
        private LocalDateTime createdAt;
    }

    @Data @Builder
    public static class MetricsDto {
        private long applications;
        private long profiles;
        private long settings;
        private long auditEvents;
    }
}
