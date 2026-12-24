package cn.richlee.bhid.common.crypto;

/**
 * BHID 跨服务内部 HTTP 签名请求头常量。
 */
public final class InternalSignHeaders {

    private InternalSignHeaders() {}

    /** 调用方应用标识（如 bhid-hub / bhid-socket / bhid-server-tenantA） */
    public static final String APP_ID = "X-BHID-App-Id";

    /** 请求毫秒时间戳 */
    public static final String TIMESTAMP = "X-BHID-Timestamp";

    /** 随机防重放 Nonce */
    public static final String NONCE = "X-BHID-Nonce";

    /** HMAC-SHA256 十六进制小写签名 */
    public static final String SIGNATURE = "X-BHID-Signature";
}
