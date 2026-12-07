package com.solucao.hexagonal.contatos.application.ports.in;

public record CadastrarContatoComando(String nome, String telefone, String email, String cep) {
}
