package com.fitness.modules.session.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Update a recorded training set")
public class UpdateSetRequest {

    @DecimalMin(value = "0.0", message = "Weight cannot be negative")
    @Digits(integer = 4, fraction = 2, message = "Invalid weight format")
    private BigDecimal weightKg;

    @Min(value = 1, message = "Reps must be greater than 0")
    @Max(value = 1000, message = "Reps are too large")
    private Integer reps;

    @DecimalMin(value = "6.0", message = "RPE must be between 6 and 10")
    @DecimalMax(value = "10.0", message = "RPE must be between 6 and 10")
    private BigDecimal rpe;

    @Min(value = 1, message = "Duration must be greater than 0")
    @Max(value = 86400, message = "Duration is too large")
    private Integer durationSec;

    @DecimalMin(value = "0.0", message = "Distance cannot be negative")
    @Digits(integer = 4, fraction = 2, message = "Invalid distance format")
    private BigDecimal distanceKm;

    private String note;
}
