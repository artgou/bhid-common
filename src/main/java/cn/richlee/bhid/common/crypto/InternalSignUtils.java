package cn.richlee.bhid.common.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * 纯 JDK 内部 HTTP 签名与验签工具（HMAC-SHA256 + 常量时间比对）。
 *
 * <p>规范待签串格式：
 * <pre>
 * {HTTP_METHOD}\n{REQUEST_PATH}\n{TIMESTAMP_MS}\n{NONCE}\n{SHA256_HEX(BODY)}
 * </pre>
 */
public final class InternalSignUtils {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private static final String SHA_256 = "SHA-256";
    private static final HexFormat HEX = HexFormat.of();

    private InternalSignUtils() {}

    /**
     * 计算字节数组的 SHA-256 小写十六进制摘要（空输入等价于空字节数组）。
     */
    public static String sha256Hex(byte[] body) {
        try {
            MessageDigest digest = MessageDigest.getInstance(SHA_256);
            byte[] input = body == null ? new byte[0] : body;
            return HEX.formatHex(digest.digest(input));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    /**
     * 计算 UTF-8 字符串的 SHA-256 小写十六进制摘要。
     */
    public static String sha256Hex(String body) {
        return sha256Hex(body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 构造规范待签串。
     */
    public static String buildCanonicalString(
            String method, String path, String timestamp, String nonce, byte[] body) {
        String normalizedMethod = method == null ? "" : method.trim().toUpperCase(Locale.ROOT);
        String normalizedPath = path == null ? "" : path.trim();
        String normalizedTimestamp = timestamp == null ? "" : timestamp.trim();
        String normalizedNonce = nonce == null ? "" : nonce.trim();
        return normalizedMethod
                + "\n"
                + normalizedPath
                + "\n"
                + normalizedTimestamp
                + "\n"
                + normalizedNonce
                + "\n"
                + sha256Hex(body);
    }

    /**
     * 生成 HMAC-SHA256 小写十六进制签名。
     */
    public static String sign(
            String secret, String method, String path, String timestamp, String nonce, byte[] body) {
        if (secret == null || secret.isEmpty()) {
            throw new IllegalArgumentException("secret must not be blank");
        }
        String canonical = buildCanonicalString(method, path, timestamp, nonce, body);
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            return HEX.formatHex(mac.doFinal(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 signature", ex);
        }
    }

    /**
     * 生成 HMAC-SHA256 小写十六进制签名（字符串 Body 重载）。
     */
    public static String sign(
            String secret, String method, String path, String timestamp, String nonce, String body) {
        return sign(
                secret,
                method,
                path,
                timestamp,
                nonce,
                body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 使用常量时间比较校验签名是否合法。
     */
    public static boolean verify(
            String secret,
            String method,
            String path,
            String timestamp,
            String nonce,
            byte[] body,
            String providedSignature) {
        if (secret == null || secret.isEmpty() || providedSignature == null || providedSignature.isBlank()) {
            return false;
        }
        String expected = sign(secret, method, path, timestamp, nonce, body);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                providedSignature.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 校验请求时间戳是否在允许的时间偏差窗口内（无溢出安全比较）。
     */
    public static boolean isTimestampValid(long timestampMs, long nowMs, long maxSkewMs) {
        if (maxSkewMs < 0) {
            throw new IllegalArgumentException("maxSkewMs must be >= 0");
        }
        long diff = timestampMs >= nowMs ? timestampMs - nowMs : nowMs - timestampMs;
        return Long.compareUnsigned(diff, maxSkewMs) <= 0;
    }
}
