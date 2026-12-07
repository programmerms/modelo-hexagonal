package com.solucao.hexagonal.contatos.it;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * Suite da JUnit Platform que executa todos os cenários Cucumber do projeto — um único
 * contexto Spring completo ({@code CucumberSpringConfiguration}), compartilhado por todas as
 * features (persistência, ViaCEP, end-to-end). Glue recursivo alcança as três subpacotes de
 * Step Definitions ({@code it.persistencia}, {@code it.viacep}, {@code it.contato}).
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.solucao.hexagonal.contatos.it")
public class CucumberIT {
}
