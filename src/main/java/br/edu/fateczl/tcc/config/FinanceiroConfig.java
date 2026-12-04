package br.edu.fateczl.tcc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class FinanceiroConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}