package com.example.bank.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
public class TransferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "from_number", nullable = false, length = 10)
    private String fromNumber;

    @Column(name = "to_number", nullable = false, length = 10)
    private String toNumber;

    @Column(name = "amount", nullable = false)
    private double amount;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected TransferEntity() {
    }

    public TransferEntity(String fromNumber, String toNumber, double amount, String status, LocalDateTime createdAt) {
        this.fromNumber = fromNumber;
        this.toNumber = toNumber;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }
}
