
package com.beautysalon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MasterRequest(
        @NotBlank
        @Size(max = 120)
        String fullName,

        @Size(max = 30)
        String phone
) {
}
