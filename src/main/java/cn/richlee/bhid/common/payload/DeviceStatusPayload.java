package cn.richlee.bhid.common.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 设备上下线状态变更载荷（发布至 {@code bhid/{tenantCode}/status/{productKey}/{deviceSn}}）。
 *
 * <p>保留旧版 {@code SocketUpPayload} 信封字段（{@code opEnum} / {@code reqId} / {@code msgType} / {@code body}）
 * 并增量扩展结构化状态字段（{@code online} / {@code tenantCode} / {@code clientIp} / {@code nodeId} / {@code reason} / {@code timestamp}），
 * 确保新旧 Socket 与 Server 滚动升级期间在同一 {@code status} 主题上双向兼容。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceStatusPayload {

    /** 兼容旧版状态信封：默认 "UP" */
    private String opEnum = "UP";

    /** 兼容旧版状态信封：请求标识（状态通知通常为 null） */
    private String reqId;

    /** 兼容旧版状态信封：消息类型（如 BizOnline） */
    private String msgType;

    /** 兼容旧版状态信封：原始状态消息体 */
    private Object body;

    /** 设备号 */
    private String sn;

    /** 协议段 */
    private String protocol;

    /** 租户编码 */
    private String tenantCode;

    /** 是否在线（true=上线，false=离线；旧版仅发信封时可为 null，消费方应回退解析 msgType/body） */
    private Boolean online;

    /** 设备客户端 IP */
    private String clientIp;

    /** 接入 Socket 节点 ID */
    private String nodeId;

    /** 状态变更原因（如 HEARTBEAT_TIMEOUT / KICKED / NORMAL_CLOSE） */
    private String reason;

    /** 变更毫秒时间戳 */
    private Long timestamp;
}
