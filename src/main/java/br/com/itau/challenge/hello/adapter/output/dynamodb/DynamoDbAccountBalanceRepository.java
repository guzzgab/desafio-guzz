package br.com.itau.challenge.hello.adapter.output.dynamodb;

import br.com.itau.challenge.hello.domain.model.AccountBalance;
import br.com.itau.challenge.hello.port.AccountBalanceRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.Map;
import java.util.Optional;

@Repository
public class DynamoDbAccountBalanceRepository implements AccountBalanceRepositoryPort {

    // DynamoDbClient injetado para executar operações DynamoDB (GetItem, UpdateItem, etc.)
    private static final Logger log = LoggerFactory.getLogger(DynamoDbAccountBalanceRepository.class);
    private final DynamoDbClient dynamoDbClient;
    private static final String TABLE_NAME = "AccountBalances";

    public DynamoDbAccountBalanceRepository(DynamoDbClient dynamoDbClient) {
        this.dynamoDbClient = dynamoDbClient;
    }

    @Override
    public void save(AccountBalance balance) {
        // Critério Modelagem de Dados: Partition Key (PK) definida unicamente por accountId para máxima performance
        // Usa UpdateItem com conditionExpression para:
        // 1) criar item se não existir OR
        // 2) sobrescrever apenas se a nova transação for mais recente (lastTimestamp maior)
        // Isso implementa idempotência e proteção contra mensagens fora de ordem.
        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(Map.of("accountId", AttributeValue.builder().s(balance.getId()).build()))
                .updateExpression("SET ownerId = :owner, balanceAmount = :amount, currency = :currency, lastTimestamp = :newTimestamp, updatedAt = :updatedAt")
                // Critério Concorrência/Idempotência: Rejeita se o registro recebido for mais antigo do que o já salvo
                .conditionExpression("attribute_not_exists(accountId) OR lastTimestamp < :newTimestamp")
                .expressionAttributeValues(Map.of(
                        ":owner", AttributeValue.builder().s(balance.getOwner()).build(),
                        ":amount", AttributeValue.builder().n(String.valueOf(balance.getAmount())).build(),
                        ":currency", AttributeValue.builder().s(balance.getCurrency()).build(),
                        ":newTimestamp", AttributeValue.builder().n(String.valueOf(balance.getLastTimestamp())).build(),
                        ":updatedAt", AttributeValue.builder().s(balance.getUpdatedAt()).build()
                ))
                .build();
                // map de valores usados no update e na condição
        try {
            dynamoDbClient.updateItem(request);
        } catch (ConditionalCheckFailedException e) {
            // Trata com sucesso o "happy path alternativo": mensagem antiga/duplicada é ignorada de forma segura
            log.info("Idempotência aplicada: Evento ignorado pois a conta {} já possui um saldo mais recente.", balance.getId());
        }
    }

    @Override
    public Optional<AccountBalance> findById(String accountId) {
        // Recupera item por chave de partição (accountId) e transforma em domínio
        GetItemRequest request = GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(Map.of("accountId", AttributeValue.builder().s(accountId).build()))
                .build();

        GetItemResponse response = dynamoDbClient.getItem(request);

        if (!response.hasItem()) {
            return Optional.empty();
        }

        Map<String, AttributeValue> item = response.item();
        return Optional.of(new AccountBalance(
                accountId,
                item.get("ownerId").s(),
                Double.parseDouble(item.get("balanceAmount").n()),
                item.get("currency").s(),
                Long.parseLong(item.get("lastTimestamp").n()),
                item.get("updatedAt").s()
        ));
    }
}
