package com.example.bank.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    @Column(name = "account_number", length = 10)
    private String number;

    @Column(name = "account_type", nullable = false, length = 20)
    private String type;

    @Column(name = "owner_name", nullable = false, length = 100)
    private String owner;

    @Column(name = "balance", nullable = false)
    private double balance;

    @Column(name = "account_limit", nullable = false)
    private double limit;

    protected AccountEntity() {
    }

    public AccountEntity(String number, String type, String owner, double balance, double limit) {
        this.number = number;
        this.type = type;
        this.owner = owner;
        this.balance = balance;
        this.limit = limit;
    }

    public String getNumber() {
        return number;
    }

    public String getType() {
        return type;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public double getLimit() {
        return limit;
    }
}
