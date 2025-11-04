package com.example.ejb.service;

import com.example.ejb.model.BeneficioEntity;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.List;

/**
 * EJB Stateless que gerencia operações de negócio relacionadas a benefícios.
 *
 * CORREÇÕES IMPLEMENTADAS:
 * - Validações de entrada (nulls, valores negativos)
 * - Pessimistic locking para evitar race conditions
 * - Validação de saldo suficiente
 * - Tratamento de erros com exceções apropriadas
 *
 * INTERFACE REMOTE: Implementa BeneficioEjbServiceRemote para acesso via JNDI
 */
@Stateless
public class BeneficioEjbService implements BeneficioEjbServiceRemote {

    @PersistenceContext(unitName = "beneficiosPU")
    private EntityManager em;

    /**
     * Transfere valor entre dois benefícios.
     *
     * CORREÇÃO DO BUG:
     * 1. Adicionadas validações de entrada
     * 2. Implementado PESSIMISTIC_WRITE lock para evitar lost updates
     * 3. Validação de saldo antes da transferência
     * 4. Exceções descritivas para cada tipo de erro
     *
     * @param fromId ID do benefício de origem
     * @param toId ID do benefício de destino
     * @param amount Valor a ser transferido
     * @throws IllegalArgumentException se os parâmetros forem inválidos
     * @throws IllegalStateException se não houver saldo suficiente
     */
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        // VALIDAÇÃO 1: Parâmetros não nulos
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("IDs de origem e destino não podem ser nulos");
        }

        if (amount == null) {
            throw new IllegalArgumentException("Valor da transferência não pode ser nulo");
        }

        // VALIDAÇÃO 2: Valor deve ser positivo
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    String.format("Valor deve ser maior que zero. Valor informado: %s", amount)
            );
        }

        // VALIDAÇÃO 3: Não pode transferir para si mesmo
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "Não é possível transferir valor para o mesmo benefício"
            );
        }

        // CORREÇÃO: Pessimistic locking para evitar race conditions
        // Isso garante que nenhuma outra transação modifique estes registros
        // até que esta transação seja concluída
        BeneficioEntity from = em.find(BeneficioEntity.class, fromId, LockModeType.PESSIMISTIC_WRITE);
        BeneficioEntity to = em.find(BeneficioEntity.class, toId, LockModeType.PESSIMISTIC_WRITE);

        // VALIDAÇÃO 4: Benefícios devem existir
        if (from == null) {
            throw new IllegalArgumentException(
                    String.format("Benefício de origem não encontrado. ID: %d", fromId)
            );
        }

        if (to == null) {
            throw new IllegalArgumentException(
                    String.format("Benefício de destino não encontrado. ID: %d", toId)
            );
        }

        // VALIDAÇÃO 5: Saldo suficiente (CORREÇÃO: previne saldo negativo)
        if (from.getValor().compareTo(amount) < 0) {
            throw new IllegalStateException(
                    String.format(
                            "Saldo insuficiente no benefício '%s'. Saldo disponível: %s, Valor solicitado: %s",
                            from.getNome(),
                            from.getValor(),
                            amount
                    )
            );
        }

        // Realizar a transferência
        BigDecimal novoSaldoFrom = from.getValor().subtract(amount);
        BigDecimal novoSaldoTo = to.getValor().add(amount);

        from.setValor(novoSaldoFrom);
        to.setValor(novoSaldoTo);

        // merge() garante que as mudanças sejam persistidas
        // Mesmo com entidades gerenciadas, é boa prática explicitar
        em.merge(from);
        em.merge(to);

        // A transação será commitada automaticamente pelo container EJB
        // devido ao comportamento padrão de @Stateless (REQUIRED)
    }

    /**
     * Busca um benefício por ID.
     *
     * @param id ID do benefício
     * @return BeneficioEntity encontrado ou null
     */
    @Override
    public BeneficioEntity findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID não pode ser nulo");
        }
        return em.find(BeneficioEntity.class, id);
    }

    /**
     * Lista todos os benefícios.
     *
     * @return Lista de benefícios
     */
    @Override
    public List<BeneficioEntity> findAll() {
        return em.createQuery("SELECT b FROM BeneficioEntity b ORDER BY b.id", BeneficioEntity.class)
                .getResultList();
    }

    /**
     * Cria um novo benefício.
     *
     * @param beneficio Benefício a ser criado
     * @return BeneficioEntity persistido
     */
    @Override
    public BeneficioEntity create(BeneficioEntity beneficio) {
        if (beneficio == null) {
            throw new IllegalArgumentException("Benefício não pode ser nulo");
        }

        if (beneficio.getNome() == null || beneficio.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do benefício é obrigatório");
        }

        if (beneficio.getValor() == null || beneficio.getValor().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor do benefício deve ser maior ou igual a zero");
        }

        em.persist(beneficio);
        return beneficio;
    }

    /**
     * Atualiza um benefício existente.
     *
     * @param beneficio Benefício com dados atualizados
     * @return BeneficioEntity atualizado
     */
    @Override
    public BeneficioEntity update(BeneficioEntity beneficio) {
        if (beneficio == null || beneficio.getId() == null) {
            throw new IllegalArgumentException("Benefício e ID não podem ser nulos");
        }

        BeneficioEntity existing = em.find(BeneficioEntity.class, beneficio.getId());
        if (existing == null) {
            throw new IllegalArgumentException(
                    String.format("Benefício não encontrado. ID: %d", beneficio.getId())
            );
        }

        return em.merge(beneficio);
    }

    /**
     * Remove um benefício.
     *
     * @param id ID do benefício a ser removido
     */
    @Override
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID não pode ser nulo");
        }

        BeneficioEntity beneficio = em.find(BeneficioEntity.class, id);
        if (beneficio == null) {
            throw new IllegalArgumentException(
                    String.format("Benefício não encontrado. ID: %d", id)
            );
        }

        em.remove(beneficio);
    }
}