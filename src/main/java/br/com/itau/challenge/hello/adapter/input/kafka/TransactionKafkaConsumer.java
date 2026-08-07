package br.com.itau.challenge.hello.adapter.input.kafka;

import tools.jackson.databind.ObjectMapper;  // em GreetingTemplateConsumer
import br.com.itau.challenge.hello.domain.model.AccountBalance;
import br.com.itau.challenge.hello.port.AccountBalanceRepositoryPort;
import br.com.itau.challenge.hello.adapter.input.kafka.dto.KafkaPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Component
public class TransactionKafkaConsumer {

    // Ouve o tópico de transações (topics property/hardcoded) e converte JSON para objetos
    // Principais responsabilidades:
    // - desserializar JSON para KafkaPayload
    // - criar modelo de domínio AccountBalance com timestamp convertido
    // - delegar persistência para a porta (AccountBalanceRepositoryPort)
    private static final Logger log = LoggerFactory.getLogger(TransactionKafkaConsumer.class);
    private final AccountBalanceRepositoryPort repositoryPort;
    private final ObjectMapper objectMapper;

    public TransactionKafkaConsumer(AccountBalanceRepositoryPort repositoryPort, ObjectMapper objectMapper) {
        this.repositoryPort = repositoryPort;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "transacoes-financeiras-processadas", groupId = "balance-update-group")
    public void consume(String message) {
        try {
            // Critério Cenários Adversos: Filtro e tratamento de Poison Pill (JSON malformado)
            KafkaPayload payload = objectMapper.readValue(message, KafkaPayload.class);
            // valida payload (Poison Pill handling)
            // converte timestamp para ISO-8601 com fuso -03:00
            // cria AccountBalance e chama repositoryPort.save(...)
            if (payload == null || payload.getAccount() == null || payload.getTransaction() == null) {
                log.warn("Mensagem inválida recebida e descartada na DLQ lógica: {}", message);
                return;
            }

            long timestampMicros = payload.getTransaction().getTimestamp();
            Instant instant = Instant.ofEpochMilli(timestampMicros / 1000);
            String isoUpdatedAt = DateTimeFormatter.ISO_OFFSET_DATE_TIME
                    .format(instant.atZone(ZoneOffset.ofHours(-3))); // Fuso exigido no contrato (-03:00)

            AccountBalance domainModel = new AccountBalance(
                    payload.getAccount().getId(),
                    payload.getAccount().getOwner(),
                    payload.getAccount().getBalance().getAmount(),
                    payload.getAccount().getBalance().getCurrency(),
                    timestampMicros,
                    isoUpdatedAt
            );

            repositoryPort.save(domainModel);

        } catch (Exception e) {
            // lançar runtime para acionar a política de retry / error handler configurado
            log.error("Erro crítico ao processar evento do Kafka: {}", e.getMessage());
            throw new RuntimeException(e); // Lança para acionar o fluxo de Retry/Erro do Container
        }
    }
}
