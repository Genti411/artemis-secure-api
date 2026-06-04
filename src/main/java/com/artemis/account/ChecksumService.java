package com.artemis.account;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * SHA-256 data-integrity checksum — the core deliverable of the CS-305
 * "Artemis Financial" assignment. A checksum over the account's canonical fields
 * lets a client detect tampering or corruption of a record in transit/at rest.
 *
 * SHA-256 is a one-way cryptographic hash: any change to the input produces a
 * completely different digest, and you cannot reverse the digest to the input.
 */
@Service
public class ChecksumService {

    public String sha256(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed present on every JVM; this never happens.
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    /** Canonical string for an account, so the checksum is stable and reproducible. */
    public String canonical(Account a) {
        return a.getId() + "|" + a.getOwner() + "|" + a.getAccountName() + "|" + a.getBalanceCents();
    }

    public String checksumOf(Account a) {
        return sha256(canonical(a));
    }
}
