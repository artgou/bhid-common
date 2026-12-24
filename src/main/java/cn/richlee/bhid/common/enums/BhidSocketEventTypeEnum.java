package cn.richlee.bhid.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Hub ➔ Socket 通过 EMQX {@code bhid/$sys/socket/event} 广播的系统控制事件类型。
 *
 * <p>新增未知枚举值时，旧版消费端通过 {@link #fromValue(String)} 安全降级为 {@link #UNKNOWN}，
 * 避免反序列化抛出异常阻断广播消费链路。
 */
public enum BhidSocketEventTypeEnum {

    /** 设备归属租户变更或重新分配 */
    ROUTE_UPDATED,

    /** 设备解绑或停用，需失效本地路由缓存 */
    ROUTE_REMOVED,

    /** 主动踢设备下线（重置 TCP 会话） */
    DEVICE_KICK,

    /** 设备连接级参数变更 */
    DEVICE_CONFIG_CHANGED,

    /** 未知事件类型（用于向后兼容未来新增广播事件） */
    UNKNOWN,
    ;

    @JsonCreator
    public static BhidSocketEventTypeEnum fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        for (BhidSocketEventTypeEnum item : values()) {
            if (item.name().equalsIgnoreCase(normalized)) {
                return item;
            }
        }
        return UNKNOWN;
    }

    public boolean isKnown() {
        return this != UNKNOWN;
    }
}
