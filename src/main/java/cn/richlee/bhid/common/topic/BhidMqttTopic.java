package cn.richlee.bhid.common.topic;

import java.util.Optional;

/**
 * BHID EMQX 主题规范构建与解析器。
 *
 * <ul>
 * <li>设备常规主题：{@code bhid/{tenantCode}/{up|down|status}/{productKey}/{deviceSn}}</li>
 * <li>同步回执主题：{@code bhid/{tenantCode}/reply/{productKey}/{deviceSn}/{requestId}}</li>
 * <li>Hub ➔ Socket 系统广播主题：{@code bhid/$sys/socket/event}</li>
 * </ul>
 * 
 */
public record BhidMqttTopic(
        String tenantCode, Direction direction, String productKey, String deviceSn, String requestId) {

    public static final String UP_FILTER = "bhid/+/up/+/+";
    public static final String DOWN_FILTER = "bhid/+/down/+/+";
    public static final String STATUS_FILTER = "bhid/+/status/+/+";
    public static final String REPLY_FILTER = "bhid/+/reply/+/+/+";

    /** Hub 向所有 Socket 节点广播设备路由变更 / 踢下线 / 参数刷新事件的系统主题 */
    public static final String SYS_SOCKET_EVENT = "bhid/$sys/socket/event";

    /** 主题方向枚举 */
    public enum Direction {
        /** 上行 */
        UP("up"),
        /** 下行 */
        DOWN("down"),
        /** 状态 */
        STATUS("status"),
        /** 回执 */
        REPLY("reply");

        /** 方向段 */
        private final String segment;

        Direction(String segment) {
            this.segment = segment;
        }

        public String segment() {
            return segment;
        }
    }

    public BhidMqttTopic {
        if (!isSegment(tenantCode)
                || direction == null
                || !isSegment(productKey)
                || !isSegment(deviceSn)
                || (direction == Direction.REPLY ? !isSegment(requestId) : requestId != null)) {
            throw new IllegalArgumentException("Invalid BHID MQTT topic segment");
        }
    }

    public static BhidMqttTopic up(String tenantCode, String productKey, String deviceSn) {
        return new BhidMqttTopic(tenantCode, Direction.UP, productKey, deviceSn, null);
    }

    public static BhidMqttTopic down(String tenantCode, String productKey, String deviceSn) {
        return new BhidMqttTopic(tenantCode, Direction.DOWN, productKey, deviceSn, null);
    }

    public static BhidMqttTopic status(String tenantCode, String productKey, String deviceSn) {
        return new BhidMqttTopic(tenantCode, Direction.STATUS, productKey, deviceSn, null);
    }

    public static BhidMqttTopic reply(String tenantCode, String productKey, String deviceSn, String requestId) {
        return new BhidMqttTopic(tenantCode, Direction.REPLY, productKey, deviceSn, requestId);
    }

    public String value() {
        String base = BhidProtocolConst.TOPIC_PREFIX
                + "/"
                + tenantCode
                + "/"
                + direction.segment
                + "/"
                + productKey
                + "/"
                + deviceSn;
        return requestId == null ? base : base + "/" + requestId;
    }

    /**
     * 解析 MQTT 主题为 BhidMqttTopic 对象
     * 
     * @param value MQTT 主题
     * @return
     */
    public static Optional<BhidMqttTopic> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String[] parts = value.split("/", -1);
        if ((parts.length != 5 && parts.length != 6) || !BhidProtocolConst.TOPIC_PREFIX.equals(parts[0])) {
            return Optional.empty();
        }
        for (Direction direction : Direction.values()) {
            if (direction.segment.equals(parts[2])) {
                try {
                    return Optional.of(new BhidMqttTopic(
                            parts[1], direction, parts[3], parts[4], parts.length == 6 ? parts[5] : null));
                } catch (IllegalArgumentException ex) {
                    return Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    /**
     * 是否是有效的主题段
     * 
     * <ul>
     * <li>不能为空</li>
     * <li>不能包含空格</li>
     * <li>不能包含/、+、#</li>
     * <li>不能包含ISO控制字符</li>
     * </ul>
     * 
     * @param value
     * @return
     */
    public static boolean isSegment(String value) {
        return value != null
                && !value.isBlank()
                && value.chars()
                        .noneMatch(ch -> Character.isISOControl(ch)
                                || Character.isWhitespace(ch)
                                || ch == '/'
                                || ch == '+'
                                || ch == '#');
    }
}
