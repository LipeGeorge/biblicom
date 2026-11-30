package com.biblicom.backend.entity.dto.Autenticacao;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroBibliotecarioRequestDTO(
    @NotBlank
    @Size(min = 3, max = 150)
    String nomeCompleto,

    @NotBlank
    @Pattern(regexp = "\\d{11}", message = "O CPF deve conter 11 dígitos.")
    String cpf,

    @NotBlank
    @Size(min = 8, max = 72)
    String senha
) {
    @AssertTrue(message = "Informe seu nome completo com pelo menos 3 caracteres.")
    public boolean isNomeCompletoValido() {
        return nomeCompleto != null && nomeCompleto.trim().length() >= 3;
    }

    @AssertTrue(message = "Informe um CPF válido.")
    public boolean isCpfValido() {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }

        return calcularDigito(cpf.substring(0, 9), 10) == Character.digit(cpf.charAt(9), 10)
            && calcularDigito(cpf.substring(0, 10), 11) == Character.digit(cpf.charAt(10), 10);
    }

    private int calcularDigito(String digitos, int pesoInicial) {
        int soma = 0;
        for (int indice = 0; indice < digitos.length(); indice++) {
            soma += Character.digit(digitos.charAt(indice), 10) * (pesoInicial - indice);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
