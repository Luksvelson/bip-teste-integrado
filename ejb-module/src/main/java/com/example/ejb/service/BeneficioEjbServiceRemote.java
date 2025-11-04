package com.example.ejb.service;

import com.example.ejb.model.BeneficioEntity;
import jakarta.ejb.Remote;
import java.math.BigDecimal;
import java.util.List;

/**
 * Interface Remote do EJB para acesso externo (via JNDI).
 *
 * Esta interface define os métodos que podem ser invocados remotamente
 * por clientes externos ao container EJB (como Spring Boot standalone).
 */
@Remote
public interface BeneficioEjbServiceRemote {

    /**
     * Transfere valor entre dois benefícios.
     *
     * @param fromId ID do benefício de origem
     * @param toId ID do benefício de destino
     * @param amount Valor a ser transferido
     * @throws IllegalArgumentException se os parâmetros forem inválidos
     * @throws IllegalStateException se não houver saldo suficiente
     */
    void transfer(Long fromId, Long toId, BigDecimal amount);

    /**
     * Busca um benefício por ID.
     *
     * @param id ID do benefício
     * @return BeneficioEntity encontrado ou null
     */
    BeneficioEntity findById(Long id);

    /**
     * Lista todos os benefícios.
     *
     * @return Lista de benefícios
     */
    List<BeneficioEntity> findAll();

    /**
     * Cria um novo benefício.
     *
     * @param beneficio Benefício a ser criado
     * @return BeneficioEntity persistido
     */
    BeneficioEntity create(BeneficioEntity beneficio);

    /**
     * Atualiza um benefício existente.
     *
     * @param beneficio Benefício com dados atualizados
     * @return BeneficioEntity atualizado
     */
    BeneficioEntity update(BeneficioEntity beneficio);

    /**
     * Remove um benefício.
     *
     * @param id ID do benefício a ser removido
     */
    void delete(Long id);
}