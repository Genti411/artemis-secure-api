package com.artemis.account;

import jakarta.persistence.*;

/** A financial account record owned by a user. */
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String owner;        // username of the owner

    @Column(nullable = false)
    private String accountName;

    @Column(nullable = false)
    private long balanceCents;   // money as integer cents — never floating point

    protected Account() { }

    public Account(String owner, String accountName, long balanceCents) {
        this.owner = owner;
        this.accountName = accountName;
        this.balanceCents = balanceCents;
    }

    public Long getId() { return id; }
    public String getOwner() { return owner; }
    public String getAccountName() { return accountName; }
    public long getBalanceCents() { return balanceCents; }
}
