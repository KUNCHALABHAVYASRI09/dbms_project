package com.configui.backend.controller;

import com.configui.backend.dto.DashboardDtos.DashboardResponse;
import com.configui.backend.dto.DashboardDtos.SettingValueDto;
import com.configui.backend.dto.SettingUpdateRequest;
import com.configui.backend.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    @Autowired
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }

    @PutMapping("/settings/value")
    public ResponseEntity<SettingValueDto> updateSetting(
            @Valid @RequestBody SettingUpdateRequest request,
            Authentication auth,
            HttpServletRequest httpRequest) {

        String actorEmail = auth.getName();
        String sourceIp   = httpRequest.getRemoteAddr();
        SettingValueDto updated = dashboardService.updateSettingValue(request, actorEmail, sourceIp);
        return ResponseEntity.ok(updated);
    }
}
