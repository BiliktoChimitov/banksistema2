package com.example.bank.api;

import com.example.bank.TransferService;

import com.example.bank.AccountNotFoundException;
import com.example.bank.domain.AccountNumber;
import com.example.bank.domain.InsufficientFundsException;
import com.example.bank.TransferLimitExceededException;
import com.example.bank.persistence.PersistentTransferService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final PersistentTransferService transferService;

    public TransferController(PersistentTransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> transfer(@Valid @RequestBody TransferRequest request) {
        transferService.transfer(
                new AccountNumber(request.fromId()),
                new AccountNumber(request.toId()),
                request.amount());
        return ResponseEntity.ok(Map.of(
                "fromId", request.fromId(),
                "toId", request.toId(),
                "amount", request.amount(),
                "status", "SUCCESS"));
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(AccountNotFoundException e) {
        return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String, String>> conflict(InsufficientFundsException e) {
        return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler({IllegalArgumentException.class, TransferLimitExceededException.class})
    public ResponseEntity<Map<String, String>> badRequest(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
