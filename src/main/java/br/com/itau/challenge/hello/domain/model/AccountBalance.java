package br.com.itau.challenge.hello.domain.model;

// Modelo de domínio imutável representando o saldo atual de uma conta.
// Usar record torna claro que é somente leitura e facilita serialização/deserialização.
public record AccountBalance(String id, String owner, double amount, String currency, long lastTimestamp, String updatedAt) {

    public AccountBalance(String id, String owner, double amount, String currency, long lastTimestamp, String updatedAt) {
        this.id = id;
        this.owner = owner;
        this.amount = amount;
        this.currency = currency;
        this.lastTimestamp = lastTimestamp;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public String getOwner() { return owner; }
    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public long getLastTimestamp() { return lastTimestamp; }
    public String getUpdatedAt() { return updatedAt; }
}