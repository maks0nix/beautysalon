
package com.beautysalon.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AppointmentRequest(

        @NotNull
        @Positive
        Long slotId,

        @NotNull
        @Positive
        Long serviceId

) {
}
