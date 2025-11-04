package com.example.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para operação de transferência entre benefícios.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para transferência entre benefícios")
public class TransferenciaDTO {

    @NotNull(message = "ID de origem é obrigatório")
    @Schema(
            description = "ID do benefício de origem (de onde sairá o valor)",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long fromId;

    @NotNull(message = "ID de destino é obrigatório")
    @Schema(
            description = "ID do benefício de destino (para onde irá o valor)",
            example = "2",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Long toId;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    @Schema(
            description = "Valor a ser transferido",
            example = "100.00",
            requiredMode = Schema.RequiredMode.REQUIRED,
            minimum = "0.01"
    )
    private BigDecimal amount;
}
