package com.configui.backend.service;

import com.configui.backend.dto.DashboardDtos.*;
import com.configui.backend.dto.SettingUpdateRequest;
import com.configui.backend.entity.*;
import com.configui.backend.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {

    private final ApplicationRepository       applicationRepo;
    private final ConfigurationProfileRepository profileRepo;
    private final SettingValueRepository      settingValueRepo;
    private final AuditLogRepository          auditLogRepo;
    private final AppUserRepository           userRepo;

    @Autowired
    public DashboardService(ApplicationRepository applicationRepo,
                            ConfigurationProfileRepository profileRepo,
                            SettingValueRepository settingValueRepo,
                            AuditLogRepository auditLogRepo,
                            AppUserRepository userRepo) {
        this.applicationRepo  = applicationRepo;
        this.profileRepo      = profileRepo;
        this.settingValueRepo = settingValueRepo;
        this.auditLogRepo     = auditLogRepo;
        this.userRepo         = userRepo;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        List<ApplicationDto> apps = applicationRepo.findAllByOrderByAppCodeAsc()
                .stream().map(this::toAppDto).toList();

        List<ProfileDto> profiles = profileRepo.findAllWithDetails()
                .stream().map(this::toProfileDto).toList();

        List<SettingValueDto> settings = settingValueRepo.findAllWithDetails()
                .stream().map(this::toSettingValueDto).toList();

        List<AuditLogDto> audits = auditLogRepo.findAllOrderByCreatedAtDesc()
                .stream().map(this::toAuditDto).toList();

        MetricsDto metrics = MetricsDto.builder()
                .applications(apps.size())
                .profiles(profiles.size())
                .settings(settings.size())
                .auditEvents(audits.size())
                .build();

        return DashboardResponse.builder()
                .applications(apps)
                .profiles(profiles)
                .settings(settings)
                .auditLogs(audits)
                .metrics(metrics)
                .build();
    }

    @Transactional
    public SettingValueDto updateSettingValue(SettingUpdateRequest request,
                                              String actorEmail,
                                              String sourceIp) {
        SettingValue sv = settingValueRepo.findById(request.getValueId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Setting value not found: " + request.getValueId()));

        AppUser actor = userRepo.findByEmail(actorEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + actorEmail));

        String regex = sv.getSettingDefinition().getValidationRegex();
        if (regex != null && !regex.isBlank()) {
            if (!request.getNewValue().matches(regex)) {
                throw new IllegalArgumentException(
                        "Value '" + request.getNewValue() + "' does not match required pattern");
            }
        }

        String oldValue = sv.getSettingValue();
        sv.setSettingValue(request.getNewValue());
        sv.setUpdatedBy(actor);
        sv.setUpdatedAt(LocalDateTime.now());
        settingValueRepo.save(sv);

        AuditLog log = new AuditLog();
        log.setActor(actor);
        log.setActionType("UPDATE");
        log.setEntityName("setting_value");
        log.setEntityId(sv.getValueId());
        log.setOldValue(oldValue);
        log.setNewValue(request.getNewValue());
        log.setSourceIp(sourceIp);
        auditLogRepo.save(log);

        return toSettingValueDto(sv);
    }

    private ApplicationDto toAppDto(Application a) {
        return ApplicationDto.builder()
                .applicationId(a.getApplicationId())
                .appCode(a.getAppCode())
                .appName(a.getAppName())
                .ownerName(a.getOwner().getFullName())
                .description(a.getDescription())
                .createdAt(a.getCreatedAt())
                .build();
    }

    private ProfileDto toProfileDto(ConfigurationProfile cp) {
        return ProfileDto.builder()
                .profileId(cp.getProfileId())
                .profileName(cp.getProfileName())
                .appCode(cp.getApplication().getAppCode())
                .appName(cp.getApplication().getAppName())
                .environmentCode(cp.getEnvironment().getEnvironmentCode())
                .environmentName(cp.getEnvironment().getEnvironmentName())
                .riskLevel(cp.getEnvironment().getRiskLevel())
                .status(cp.getStatus())
                .createdAt(cp.getCreatedAt())
                .build();
    }

    private SettingValueDto toSettingValueDto(SettingValue sv) {
        SettingDefinition sd = sv.getSettingDefinition();
        return SettingValueDto.builder()
                .valueId(sv.getValueId())
                .settingKey(sd.getSettingKey())
                .displayName(sd.getDisplayName())
                .dataType(sd.getDataType())
                .categoryName(sd.getCategory().getCategoryName())
                .appCode(sd.getApplication().getAppCode())
                .environmentCode(sv.getProfile().getEnvironment().getEnvironmentCode())
                .profileName(sv.getProfile().getProfileName())
                .settingValue(sv.getIsEncrypted() ? "••••••••" : sv.getSettingValue())
                .isEncrypted(sv.getIsEncrypted())
                .updatedByName(sv.getUpdatedBy().getFullName())
                .updatedAt(sv.getUpdatedAt())
                .build();
    }

    private AuditLogDto toAuditDto(AuditLog al) {
        return AuditLogDto.builder()
                .auditId(al.getAuditId())
                .actorName(al.getActor() != null ? al.getActor().getFullName() : "System")
                .actorEmail(al.getActor() != null ? al.getActor().getEmail() : "")
                .actionType(al.getActionType())
                .entityName(al.getEntityName())
                .entityId(al.getEntityId())
                .oldValue(al.getOldValue())
                .newValue(al.getNewValue())
                .sourceIp(al.getSourceIp())
                .createdAt(al.getCreatedAt())
                .build();
    }
}
