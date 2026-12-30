package cn.richlee.bhid.common.crypto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class InternalSignUtilsTest {
    @Test
    void rejectsWhitespaceSecret() {
        assertThrows(IllegalArgumentException.class,
                () -> InternalSignUtils.sign("  ", "POST", "/", "1", "n", ""));
        assertFalse(InternalSignUtils.verify("  ", "POST", "/", "1", "n", null, "x"));
    }


    @Test
    void signsAndVerifiesConsistently() {
        String secret = "bhid-internal-secret-2026";
        String method = "post";
        String path = "/internal-api/hub/sync-auth";
        String ts = "1766560000000";
        String nonce = "n-abc-123";
        byte[] body = "{\"deviceSn\":\"SN001\"}".getBytes(StandardCharsets.UTF_8);

        String sig = InternalSignUtils.sign(secret, method, path, ts, nonce, body);
        assertEquals(64, sig.length());
        assertEquals(sig, InternalSignUtils.sign(secret, "POST", path, ts, nonce, "{\"deviceSn\":\"SN001\"}"));

        assertTrue(InternalSignUtils.verify(secret, "POST", path, ts, nonce, body, sig));
        assertTrue(InternalSignUtils.verify(secret, "POST", path, ts, nonce, body, sig.toUpperCase()));

        // Tamper checks
        assertFalse(InternalSignUtils.verify(secret, "GET", path, ts, nonce, body, sig));
        assertFalse(InternalSignUtils.verify(secret, "POST", "/internal-api/other", ts, nonce, body, sig));
        assertFalse(InternalSignUtils.verify(secret, "POST", path, ts, "other-nonce", body, sig));
        assertFalse(InternalSignUtils.verify(secret, "POST", path, ts, nonce, "{}".getBytes(StandardCharsets.UTF_8), sig));
        assertFalse(InternalSignUtils.verify("wrong-secret", "POST", path, ts, nonce, body, sig));
        assertFalse(InternalSignUtils.verify(secret, "POST", path, ts, nonce, body, null));
    }

    @Test
    void validatesTimestampSkewAndExtremeLongBoundaries() {
        // 正常区间、端点与越界一步
        assertTrue(InternalSignUtils.isTimestampValid(100_000L, 105_000L, 30_000L));
        assertTrue(InternalSignUtils.isTimestampValid(105_000L, 100_000L, 5_000L));
        assertTrue(InternalSignUtils.isTimestampValid(100_000L, 130_000L, 30_000L));
        assertFalse(InternalSignUtils.isTimestampValid(100_000L, 130_001L, 30_000L));
        assertFalse(InternalSignUtils.isTimestampValid(130_001L, 100_000L, 30_000L));

        // 极端 long 边界防溢出
        assertFalse(InternalSignUtils.isTimestampValid(Long.MIN_VALUE, 0L, 30_000L));
        assertFalse(InternalSignUtils.isTimestampValid(0L, Long.MIN_VALUE, 30_000L));
        assertFalse(InternalSignUtils.isTimestampValid(Long.MIN_VALUE, Long.MAX_VALUE, 30_000L));
        assertFalse(InternalSignUtils.isTimestampValid(Long.MAX_VALUE, Long.MIN_VALUE, Long.MAX_VALUE));
        assertFalse(InternalSignUtils.isTimestampValid(0L, Long.MIN_VALUE, Long.MAX_VALUE));
        assertTrue(InternalSignUtils.isTimestampValid(-1L, Long.MIN_VALUE, Long.MAX_VALUE));
        assertTrue(InternalSignUtils.isTimestampValid(Long.MIN_VALUE, Long.MIN_VALUE, 0L));
        assertTrue(InternalSignUtils.isTimestampValid(Long.MAX_VALUE, Long.MAX_VALUE, 0L));

        assertThrows(
                IllegalArgumentException.class,
                () -> InternalSignUtils.sign("", "GET", "/test", "1", "n", new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> InternalSignUtils.isTimestampValid(1L, 1L, -1L));
    }
}
