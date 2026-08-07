package br.com.itau.challenge.hello.adapter.input.web;

import br.com.itau.challenge.hello.domain.model.AccountBalance;
import br.com.itau.challenge.hello.port.AccountBalanceRepositoryPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/balances")
public class BalanceRestController {

    // Controlador REST que expõe consulta de saldo por accountId (UUID).
    // Valida UUID, chama a porta de persistência e retorna JSON com o formato exigido.
    private final AccountBalanceRepositoryPort repositoryPort;

    @Autowired  // ✅ Adicione isto
    public BalanceRestController(AccountBalanceRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getBalance(@PathVariable String accountId) {
        // Critério Cenários Adversos: Validação rígida do parâmetro UUID antes de acessar o banco
        // valida accountId -> UUID.fromString(...) (ou anotações de validação)
        // repositoryPort.findById(accountId)
        // se vazio -> 404 com mensagem
        // se presente -> retornar id, owner, balance:{amount,currency}, updated_at
        try {
            UUID.fromString(accountId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "O identificador da conta deve ser um UUID válido."));
        }

        Optional<AccountBalance> balanceOpt = repositoryPort.findById(accountId);

        // Critério Testes/Corner Cases: Retorno correto para conta inexistente
        if (balanceOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Conta não encontrada."));
        }

        AccountBalance balance = balanceOpt.get();

        // Contrato de resposta exatamente igual ao exigido na Imagem 5
        return ResponseEntity.ok(Map.of(
                "id", balance.getId(),
                "owner", balance.getOwner(),
                "balance", Map.of(
                        "amount", balance.getAmount(),
                        "currency", balance.getCurrency()
                ),
                "updated_at", balance.getUpdatedAt()
        ));
    }
}