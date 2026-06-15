package com.configui.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SettingUpdateRequest {

    @NotNull(message = "valueId is required")
    private Long valueId;

    @NotBlank(message = "newValue is required")
    private String newValue;
}
