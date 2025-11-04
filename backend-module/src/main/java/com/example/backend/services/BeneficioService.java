package com.example.backend.services;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.ejb.model.BeneficioEntity;
import com.example.ejb.service.BeneficioEjbServiceRemote;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service do Spring Boot que integra com o EJB remoto.
 *
 * INTEGRAÇÃO REMOTE EJB:
 * - Usa BeneficioEjbServiceRemote obtido via JNDI lookup
 * - Delega TODAS as operações de negócio para o EJB
 * - O EJB roda em um servidor Jakarta EE separado (WildFly/TomEE)
 * - Comunicação via protocolo EJB remoto
 */
@Service
@Slf4j
public class BeneficioService {

    /**
     * EJB remoto injetado via Spring Bean (configurado em EjbConfig).
     * O Spring faz o lookup JNDI e disponibiliza como bean.
     */
    @Autowired
    private BeneficioEjbServiceRemote ejbService;

    /**
     * Lista todos os benefícios.
     * Delega para o EJB remoto.
     */
    public List<BeneficioDTO> listarTodos() {
        log.info("Listando todos os benefícios via EJB remoto");

        try {
            List<BeneficioEntity> beneficios = ejbService.findAll();
            return beneficios.stream()
                    .map(this::toDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erro ao listar benefícios via EJB: {}", e.getMessage());
            throw new RuntimeException("Erro ao comunicar com EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Busca benefício por ID.
     * Delega para o EJB remoto.
     */
    public BeneficioDTO buscarPorId(Long id) {
        log.info("Buscando benefício por ID: {} via EJB remoto", id);

        try {
            BeneficioEntity beneficio = ejbService.findById(id);
            if (beneficio == null) {
                log.error("Benefício não encontrado: {}", id);
                throw new BeneficioNotFoundException("Benefício não encontrado: " + id);
            }
            return toDTO(beneficio);
        } catch (BeneficioNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao buscar benefício via EJB: {}", e.getMessage());
            throw new RuntimeException("Erro ao comunicar com EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Cria um novo benefício.
     * Delega para o EJB remoto.
     */
    public BeneficioDTO criar(BeneficioDTO dto) {
        log.info("Criando novo benefício: {} via EJB remoto", dto.getNome());

        try {
            BeneficioEntity beneficio = new BeneficioEntity();
            beneficio.setNome(dto.getNome());
            beneficio.setValor(dto.getValor());

            beneficio = ejbService.create(beneficio);

            log.info("Benefício criado com ID: {}", beneficio.getId());
            return toDTO(beneficio);
        } catch (Exception e) {
            log.error("Erro ao criar benefício via EJB: {}", e.getMessage());
            throw new RuntimeException("Erro ao comunicar com EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Atualiza um benefício existente.
     * Delega para o EJB remoto.
     */
    public BeneficioDTO atualizar(Long id, BeneficioDTO dto) {
        log.info("Atualizando benefício ID: {} via EJB remoto", id);

        try {
            // Busca o benefício existente
            BeneficioEntity beneficio = ejbService.findById(id);
            if (beneficio == null) {
                log.error("Benefício não encontrado para atualização: {}", id);
                throw new BeneficioNotFoundException("Benefício não encontrado: " + id);
            }

            // Atualiza os dados
            beneficio.setNome(dto.getNome());
            beneficio.setValor(dto.getValor());

            // Salva via EJB
            beneficio = ejbService.update(beneficio);

            log.info("Benefício atualizado: {}", id);
            return toDTO(beneficio);
        } catch (BeneficioNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erro ao atualizar benefício via EJB: {}", e.getMessage());
            throw new RuntimeException("Erro ao comunicar com EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Deleta um benefício.
     * Delega para o EJB remoto.
     */
    public void deletar(Long id) {
        log.info("Deletando benefício ID: {} via EJB remoto", id);

        try {
            ejbService.delete(id);
            log.info("Benefício deletado: {}", id);
        } catch (Exception e) {
            log.error("Erro ao deletar benefício via EJB: {}", e.getMessage());
            throw new RuntimeException("Erro ao comunicar com EJB: " + e.getMessage(), e);
        }
    }

    /**
     * TRANSFERÊNCIA - Delega para o EJB remoto corrigido.
     *
     * O EJB implementa:
     * - Pessimistic locking (PESSIMISTIC_WRITE)
     * - Validações completas
     * - Prevenção de saldo negativo
     * - Tratamento de race conditions
     */
    public void transferir(TransferenciaDTO dto) {
        log.info("Transferindo {} de {} para {} via EJB remoto",
                dto.getAmount(), dto.getFromId(), dto.getToId());

        try {
            // DELEGA PARA O EJB REMOTO CORRIGIDO
            // O EJB gerencia a transação e garante consistência
            ejbService.transfer(dto.getFromId(), dto.getToId(), dto.getAmount());

            log.info("Transferência realizada com sucesso via EJB");
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Exceções de validação do EJB
            log.error("Erro de validação na transferência: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            // Erro de comunicação remota
            log.error("Erro ao comunicar com EJB durante transferência: {}", e.getMessage());
            throw new RuntimeException("Erro ao comunicar com EJB: " + e.getMessage(), e);
        }
    }

    /**
     * Converte entidade para DTO.
     */
    private BeneficioDTO toDTO(BeneficioEntity entity) {
        BeneficioDTO dto = new BeneficioDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setValor(entity.getValor());
        return dto;
    }
}

/**
 * Exceção customizada para benefício não encontrado.
 */
class BeneficioNotFoundException extends RuntimeException {
    public BeneficioNotFoundException(String message) {
        super(message);
    }
}