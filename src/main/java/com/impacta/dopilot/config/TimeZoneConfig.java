package com.impacta.dopilot.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
@Slf4j
public class TimeZoneConfig {

    @PostConstruct
    public void init() {
        // Define o timezone para America/Sao_Paulo para toda a JVM
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        System.setProperty("user.timezone", "America/Sao_Paulo");

        // Atualiza as propriedades relacionadas a data/hora do Spring
        System.setProperty("spring.jackson.time-zone", "America/Sao_Paulo");
        System.setProperty("spring.jpa.properties.hibernate.jdbc.time_zone", "America/Sao_Paulo");

        log.info("Timezone configurado para: {}", TimeZone.getDefault().getID());
    }
}
