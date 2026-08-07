package br.com.itau.challenge.hello.adapter.input.kafka.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// DTOs usados apenas para desserialização dos eventos Kafka.
// IMPORTANTE: records são imutáveis — evite setters.
// Jackson (com suporte a records) mapeia diretamente os campos.
public record KafkaPayload(
        @JsonProperty("transaction") Transaction transaction,
        @JsonProperty("account") Account account
) {
    public Transaction getTransaction() { return transaction; }
    public Account getAccount() { return account; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Transaction(long timestamp) {
        // getter gerado: timestamp()
        public long getTimestamp() { return timestamp; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Account(String id, String owner, Balance balance) {
        public String getId() { return id; }
        public String getOwner() { return owner; }
        public Balance getBalance() { return balance; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Balance(double amount, String currency) {
        public double getAmount() { return amount; }
        public String getCurrency() { return currency; }
    }
}