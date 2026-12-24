package cn.richlee.bhid.common.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 平台向设备下发的标准下行指令载荷（发布至 {@code bhid/{tenantCode}/down/{productKey}/{deviceSn}}）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceDownPayload {

    /** 平台生成的指令标识，随执行回执原样返回 */
    private String reqId;

    /** 指令名，如 TTS、OIL、CONFIG */
    private String opEnum;

    /** 设备号 */
    private String sn;

    /** 指令参数 JSON */
    private String body;

    /** 集群模式下指定当前持有 TCP 连接的 Socket 节点 ID */
    private String nodeId;

    /** 连接代际标识（防止旧连接误消费） */
    private String generation;

    /** 指令过期毫秒时间戳 */
    private Long expiresAt;

    /** 下发毫秒时间戳 */
    private Long timestamp;
}
