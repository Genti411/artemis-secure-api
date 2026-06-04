package com.artemis.account;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChecksumServiceTest {

    private final ChecksumService svc = new ChecksumService();

    @Test
    void sha256_matches_known_vector() {
        // The canonical SHA-256 of "abc".
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            svc.sha256("abc"));
    }

    @Test
    void any_change_changes_the_digest() {
        String a = svc.sha256("balance=10000");
        String b = svc.sha256("balance=10001");
        assertNotEquals(a, b, "a one-cent change must produce a different checksum");
    }

    @Test
    void account_checksum_is_stable_and_reproducible() {
        Account acct = new Account("alice", "Checking", 250_00);
        String first = svc.checksumOf(acct);
        String second = svc.checksumOf(acct);
        assertEquals(first, second);
        assertEquals(64, first.length(), "SHA-256 hex is 64 chars");
    }
}
