package cn.richlee.bhid.common.payload;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import cn.richlee.bhid.common.enums.BhidSocketEventTypeEnum;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Hub ➔ Socket 通过 EMQX {@code bhid/$sys/socket/event} 广播的系统控制事件载荷。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SocketSysEventPayload {

    /** 全局事件唯一 ID（用于幂等去重与链路追踪） */
    private String eventId;

    /** 事件类型 */
    private BhidSocketEventTypeEnum eventType;

    /** 设备号 */
    private String deviceSn;

    /** 变更前租户编码（可选） */
    private String oldTenantCode;

    /** 变更后租户编码（ROUTE_UPDATED 时必填） */
    private String newTenantCode;

    /** 产品/协议段 */
    private String productKey;

    /** 变更或踢下线原因 */
    private String reason;

    /** 路由版本号（用于防止乱序旧事件覆盖新路由） */
    private Long version;

    /** 事件发布毫秒时间戳 */
    private Long timestamp;

    /** 扩展参数（向后兼容预留） */
    private Map<String, Object> ext;
}
