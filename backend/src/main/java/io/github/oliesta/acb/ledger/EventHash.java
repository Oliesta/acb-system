package io.github.oliesta.acb.ledger;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** The hashes described in docs/domains/ledger/rules.md (LED-010). */
final class EventHash {

    static final byte[] BEFORE_FIRST_EVENT = new byte[32];

    private static final byte LEAF = 0x00;
    private static final byte CHAIN = 0x02;

    private EventHash() {}

    static byte[] leaf(byte[] salt, String payload) {
        return sha256(LEAF, salt, payload.getBytes(StandardCharsets.UTF_8));
    }

    static byte[] chain(byte[] previous, byte[] leaf) {
        return sha256(CHAIN, previous, leaf);
    }

    private static byte[] sha256(byte prefix, byte[] first, byte[] second) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(prefix);
            digest.update(first);
            return digest.digest(second);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every Java platform must provide SHA-256", e);
        }
    }
}
