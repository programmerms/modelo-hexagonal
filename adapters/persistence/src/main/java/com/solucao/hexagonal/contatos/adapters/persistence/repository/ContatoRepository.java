package com.solucao.hexagonal.contatos.adapters.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.ContatoEntity;

public interface ContatoRepository extends JpaRepository<ContatoEntity, UUID> {
}
