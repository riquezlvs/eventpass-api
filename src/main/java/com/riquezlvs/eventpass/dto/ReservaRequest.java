package com.riquezlvs.eventpass.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReservaRequest(
        @NotNull Long eventoId,
        @NotNull Long loteId,
        @Min(1) int quantidade,
        @NotBlank String cpfComprador
) {
}
