package cn.richlee.bhid.common.topic;

/**
 * BHID 设备协议段与主题前缀常量（原 {@code jrdp-module-socket-api} 迁移收纳）。
 */
public final class BhidProtocolConst {

    private BhidProtocolConst() {
    }

    /** EMQX 主题根前缀 */
    public static final String TOPIC_PREFIX = "bhid";

    /** RTK工牌协议段 */
    public static final String PROTOCOL_JT808 = "jt808";

    /** 博湖自研设备协议段 */
    public static final String PROTOCOL_BOHU = "bohu";

    /** Petour 手表协议段 */
    public static final String PROTOCOL_PETOUR = "petour";

    /** 直连 MQTT 协议段 */
    public static final String PROTOCOL_MQTT = "mqtt";

    /** 调试日志协议段 */
    public static final String PROTOCOL_DEBUG = "debug";
}
