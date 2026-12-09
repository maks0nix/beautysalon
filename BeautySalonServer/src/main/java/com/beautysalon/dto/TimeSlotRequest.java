
package com.beautysalon.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record TimeSlotRequest(

        @NotNull
        @Positive
        Long masterId,

        @NotNull
        LocalDateTime startsAt,

        @NotNull
        LocalDateTime endsAt

) {
}
