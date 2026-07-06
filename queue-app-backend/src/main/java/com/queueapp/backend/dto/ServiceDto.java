package com.queueapp.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceDto {

    private Long id;

    @NotBlank(message = "Service name is required")
    @Size(max = 100, message = "Service name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Service description is required")
    @Size(max = 500, message = "Service description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Service duration is required")
    private Integer durationMinutes;

    private Integer maxCapacity;

    private Boolean isActive;
}
