
package com.beautysalon.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ServiceRequest(
        @NotBlank String name,
        String description,
        @NotNull @Positive Integer durationMinutes,
        @NotNull @DecimalMin("0.0") BigDecimal price
) {
}
