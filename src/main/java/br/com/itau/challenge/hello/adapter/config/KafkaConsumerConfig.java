package br.com.itau.challenge.hello.adapter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class KafkaConsumerConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerConfig.class);

    // Declara um DefaultErrorHandler como bean para o container Kafka
    // - aqui você pode adicionar políticas de retry e backoff
    // - também é o lugar para logar ou enviar mensagens para DLQ em caso de payload inválido
    @Bean
    public DefaultErrorHandler errorHandler() {
        return new DefaultErrorHandler((record, exception) ->
                log.warn("Mensagem inválida recebida e descartada (DLQ lógica): {}", record.value(), exception)
        );
    }
}
