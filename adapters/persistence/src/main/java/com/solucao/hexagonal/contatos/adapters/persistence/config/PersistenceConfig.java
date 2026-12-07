package com.solucao.hexagonal.contatos.adapters.persistence.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.solucao.hexagonal.contatos.adapters.persistence.repository")
public class PersistenceConfig {
}
