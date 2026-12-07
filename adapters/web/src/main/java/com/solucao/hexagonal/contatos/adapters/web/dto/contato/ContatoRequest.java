package com.solucao.hexagonal.contatos.adapters.web.dto.contato;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ContatoRequest(
		@NotBlank(message = "Nome é obrigatório") String nome,
		@NotBlank(message = "Telefone é obrigatório") String telefone,
		@NotBlank(message = "Email é obrigatório") @Email(message = "Email inválido") String email,
		@NotBlank(message = "CEP é obrigatório") @Pattern(regexp = "\\d{8}", message = "CEP deve conter 8 dígitos") String cep) {
}
