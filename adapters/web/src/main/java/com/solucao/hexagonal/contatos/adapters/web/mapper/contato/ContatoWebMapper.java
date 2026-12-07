package com.solucao.hexagonal.contatos.adapters.web.mapper.contato;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoRequest;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ContatoResponse;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Contato;
import com.solucao.hexagonal.contatos.application.core.domain.contato.enums.SituacaoContatoEnum;
import com.solucao.hexagonal.contatos.application.ports.in.CadastrarContatoComando;

// injectionStrategy = CONSTRUCTOR: permite instanciar o impl diretamente em teste
// unitário (new ContatoWebMapperImpl(new EnderecoWebMapperImpl())), sem contexto Spring.
@Mapper(componentModel = "spring", uses = EnderecoWebMapper.class, injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ContatoWebMapper {

	CadastrarContatoComando toComando(ContatoRequest request);

	ContatoResponse toResponse(Contato contato);

	// MapStruct detecta este método default e o usa automaticamente para o campo
	// "situacao" (SituacaoContatoEnum -> String), sem precisar de @Mapping(expression=...).
	default String toDescricao(final SituacaoContatoEnum situacao) {
		return situacao.getDescription();
	}

}
