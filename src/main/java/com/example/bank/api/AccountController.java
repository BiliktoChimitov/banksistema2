package com.example.bank.api;

import com.example.bank.AccountNumber;
import com.example.bank.BankAccount;
import com.example.bank.BankService;
import com.example.bank.CreditAccount;
import com.example.bank.DebitAccount;
import com.example.bank.SavingsAccount;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final BankService bankService;

    public AccountController(BankService bankService) {
        this.bankService = bankService;
    }

    @GetMapping
    public List<AccountResponse> list() {
        return bankService.sortedByNumber().stream()
                .map(AccountResponse::fromDomain)
                .toList();
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable String id) {
        BankAccount account = bankService.findAccount(new AccountNumber(id));
        if (account == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found: " + id);
        }
        return AccountResponse.fromDomain(account);
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        AccountNumber number = new AccountNumber(request.number());
        if (bankService.findAccount(number) != null) {
            throw new IllegalArgumentException("Account already exists: " + request.number());
        }
        BankAccount account = toDomain(request, number);
        bankService.openAccount(account);
        return ResponseEntity
                .created(URI.create("/api/accounts/" + number.value()))
                .body(AccountResponse.fromDomain(account));
    }

    private BankAccount toDomain(CreateAccountRequest request, AccountNumber number) {
        return switch (request.type()) {
            case "DEBIT" -> new DebitAccount(number, request.owner(), request.balance());
            case "SAVINGS" -> new SavingsAccount(number, request.owner(), request.balance(), request.limit());
            case "CREDIT" -> new CreditAccount(number, request.owner(), request.balance(), request.limit());
            default -> throw new IllegalArgumentException("Unknown account type: " + request.type());
        };
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
