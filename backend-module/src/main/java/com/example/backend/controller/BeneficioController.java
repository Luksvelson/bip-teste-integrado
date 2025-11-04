package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.services.BeneficioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/beneficios")
@RequiredArgsConstructor
@Tag(name = "Benefícios", description = "Endpoints para gerenciamento de benefícios")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:4200}")
public class BeneficioController {

    private final BeneficioService service;

    @GetMapping
    @Operation(
            summary = "Listar todos os benefícios",
            description = "Retorna uma lista com todos os benefícios cadastrados no sistema"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Lista de benefícios retornada com sucesso"
    )
    public ResponseEntity<List<BeneficioDTO>> listarTodos() {
        List<BeneficioDTO> beneficios = service.listarTodos();
        return ResponseEntity.ok(beneficios);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar benefício por ID",
            description = "Retorna os detalhes de um benefício específico"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Benefício encontrado"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Benefício não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<BeneficioDTO> buscarPorId(
            @Parameter(description = "ID do benefício", example = "1")
            @PathVariable Long id) {
        BeneficioDTO beneficio = service.buscarPorId(id);
        return ResponseEntity.ok(beneficio);
    }

    @PostMapping
    @Operation(
            summary = "Criar novo benefício",
            description = "Cadastra um novo benefício no sistema"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Benefício criado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<BeneficioDTO> criar(
            @Valid @RequestBody BeneficioDTO dto) {
        BeneficioDTO criado = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar benefício",
            description = "Atualiza os dados de um benefício existente"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Benefício atualizado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Benefício não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<BeneficioDTO> atualizar(
            @Parameter(description = "ID do benefício", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody BeneficioDTO dto) {
        BeneficioDTO atualizado = service.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Deletar benefício",
            description = "Remove um benefício do sistema"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Benefício deletado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Benefício não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do benefício", example = "1")
            @PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transferir")
    @Operation(
            summary = "Transferir valor entre benefícios",
            description = "Transfere um valor de um benefício para outro usando o EJB corrigido"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Transferência realizada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou saldo insuficiente",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Benefício de origem ou destino não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<TransferenciaResponseDTO> transferir(
            @Valid @RequestBody TransferenciaDTO dto) {
        service.transferir(dto);

        TransferenciaResponseDTO response = new TransferenciaResponseDTO(
                "Transferência realizada com sucesso",
                dto.getFromId(),
                dto.getToId(),
                dto.getAmount()
        );

        return ResponseEntity.ok(response);
    }
}

/**
 * DTO para resposta de erro padronizada.
 */
@Schema(description = "Resposta de erro")
record ErrorResponse(
        @Schema(description = "Timestamp do erro", example = "2024-01-15T10:30:00")
        String timestamp,

        @Schema(description = "Código HTTP", example = "400")
        int status,

        @Schema(description = "Tipo do erro", example = "Bad Request")
        String error,

        @Schema(description = "Mensagem de erro", example = "Saldo insuficiente")
        String message,

        @Schema(description = "Caminho da requisição", example = "/api/beneficios/transferir")
        String path
) {}

/**
 * DTO para resposta de transferência.
 */
@Schema(description = "Resposta de transferência realizada")
record TransferenciaResponseDTO(
        @Schema(description = "Mensagem de sucesso", example = "Transferência realizada com sucesso")
        String message,

        @Schema(description = "ID do benefício de origem", example = "1")
        Long fromId,

        @Schema(description = "ID do benefício de destino", example = "2")
        Long toId,

        @Schema(description = "Valor transferido", example = "100.00")
        java.math.BigDecimal amount
) {}

