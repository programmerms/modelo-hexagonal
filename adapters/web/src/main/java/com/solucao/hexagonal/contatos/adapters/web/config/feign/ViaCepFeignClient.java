package com.solucao.hexagonal.contatos.adapters.web.config.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.solucao.hexagonal.contatos.adapters.web.dto.contato.ViaCepResponse;

@FeignClient(name = "viacep", url = "${viacep.url}", configuration = ViaCepFeignConfig.class)
public interface ViaCepFeignClient {

	@GetMapping("/{cep}/json/")
	ViaCepResponse buscarPorCep(@PathVariable("cep") String cep);

}
