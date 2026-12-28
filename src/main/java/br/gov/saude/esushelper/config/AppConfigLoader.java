package br.gov.saude.esushelper.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.io.InputStream;

public final class AppConfigLoader {

    private final ObjectMapper mapper;

    public AppConfigLoader() {
        this.mapper = new ObjectMapper(new YAMLFactory());
        this.mapper.findAndRegisterModules();
    }

    public AppConfig load() {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream("application.yml")) {
            if (in == null) {
                throw new IllegalStateException("Arquivo application.yml não encontrado no classpath.");
            }
            return mapper.readValue(in, AppConfig.class);
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao carregar application.yml: " + e.getMessage(), e);
        }
    }
}
