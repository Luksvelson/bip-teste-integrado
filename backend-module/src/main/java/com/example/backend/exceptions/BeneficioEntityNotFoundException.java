package com.example.backend.exceptions;

/**
 * Exceção customizada para benefício não encontrado.
 */
public class BeneficioEntityNotFoundException extends RuntimeException {
    public BeneficioEntityNotFoundException(String message) {
        super(message);
    }
}
