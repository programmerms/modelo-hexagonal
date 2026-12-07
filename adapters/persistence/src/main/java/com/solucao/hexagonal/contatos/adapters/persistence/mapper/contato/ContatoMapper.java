package com.solucao.hexagonal.contatos.adapters.persistence.mapper.contato;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.ContatoEntity;
import com.solucao.hexagonal.contatos.adapters.persistence.entity.contato.EnderecoEmbeddable;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;

@Mapper(componentModel = "spring")
public interface ContatoMapper {

	Contato toDomain(ContatoEntity entity);

	// "version" é controlado pelo JPA (bloqueio otimista) e não existe no domínio;
	// ignorado explicitamente para satisfazer -Amapstruct.unmappedTargetPolicy=ERROR.
	@Mapping(target = "version", ignore = true)
	ContatoEntity toEntity(Contato domain);

	Endereco toDomain(EnderecoEmbeddable embeddable);

	EnderecoEmbeddable toEmbeddable(Endereco endereco);

}
