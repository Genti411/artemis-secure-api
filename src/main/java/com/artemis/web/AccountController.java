package com.artemis.web;

import com.artemis.account.Account;
import com.artemis.account.AccountRepository;
import com.artemis.account.ChecksumService;
import com.artemis.web.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Protected account endpoints (require a valid JWT). Every response carries a
 * SHA-256 checksum so the client can verify record integrity. Users can only see
 * and create their own accounts — authorization is enforced from the JWT subject.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository accounts;
    private final ChecksumService checksums;

    public AccountController(AccountRepository accounts, ChecksumService checksums) {
        this.accounts = accounts;
        this.checksums = checksums;
    }

    @GetMapping
    public List<AccountResponse> list(Authentication auth) {
        return accounts.findByOwner(auth.getName()).stream().map(this::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<AccountResponse> create(Authentication auth,
                                                  @Valid @RequestBody AccountRequest req) {
        Account saved = accounts.save(new Account(auth.getName(), req.accountName(), req.balanceCents()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}/checksum")
    public AccountResponse checksum(Authentication auth, @PathVariable Long id) {
        Account a = accounts.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "no such account"));
        if (!a.getOwner().equals(auth.getName())) {
            // Don't leak existence of other users' records.
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no such account");
        }
        return toResponse(a);
    }

    private AccountResponse toResponse(Account a) {
        return new AccountResponse(a.getId(), a.getOwner(), a.getAccountName(),
                a.getBalanceCents(), checksums.checksumOf(a));
    }
}
