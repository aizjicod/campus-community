package com.campuscommunity.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void acceptsOnlyTheCorrectPassword() {
        String stored = PasswordUtil.hash("correct-password");
        assertTrue(PasswordUtil.verify("correct-password", stored));
        assertFalse(PasswordUtil.verify("wrong-password", stored));
    }

    @Test
    void usesANewSaltEachTime() {
        assertNotEquals(PasswordUtil.hash("same"), PasswordUtil.hash("same"));
    }

    @Test
    void rejectsMissingOrDamagedHashes() {
        assertFalse(PasswordUtil.verify("password", null));
        assertFalse(PasswordUtil.verify("password", "not-a-hash"));
        assertFalse(PasswordUtil.verify("password", "pbkdf2_sha256$abc$!!$!!"));
    }
}
