package com.solucao.hexagonal.contatos.adapters.web.mapper.contato;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.EnderecoResponse;
import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ViaCepResponse;
import com.solucao.hexagonal.contatos.application.core.domain.contato.Endereco;

@Mapper(componentModel = "spring")
public interface EnderecoWebMapper {

	// a ViaCEP sempre devolve "cep" formatado com hífen (ex.: "01310-100"); o domínio
	// exige só os 8 dígitos, então normalizamos aqui, na borda com o provedor externo.
	@Mapping(source = "localidade", target = "cidade")
	@Mapping(target = "cep", qualifiedByName = "normalizarCep")
	Endereco toDomain(ViaCepResponse viaCepResponse);

	EnderecoResponse toResponse(Endereco endereco);

	@Named("normalizarCep")
	default String normalizarCep(final String cep) {
		return cep == null ? null : cep.replaceAll("\\D", "");
	}

}
