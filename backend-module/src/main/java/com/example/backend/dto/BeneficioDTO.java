package com.example.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO (Data Transfer Object) para transferência de dados de benefício.
 * Usado para entrada e saída da API REST.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados de um benefício")
public class BeneficioDTO {

    @Schema(
            description = "ID único do benefício",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    @Schema(
            description = "Nome descritivo do benefício",
            example = "Vale Alimentação",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String nome;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.0", inclusive = true, message = "Valor deve ser maior ou igual a zero")
    @Schema(
            description = "Valor monetário do benefício",
            example = "500.00",
            requiredMode = Schema.RequiredMode.REQUIRED,
            minimum = "0"
    )
    private BigDecimal valor;
}
