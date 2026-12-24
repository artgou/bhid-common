package cn.richlee.bhid.common.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 设备上行标准载荷（发布至 {@code bhid/{tenantCode}/up/{productKey}/{deviceSn}}）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceUpPayload {

    /** 操作名，主服务按它分发 */
    private String opEnum = "UP";

    /** 请求标识，主服务处理后按它回执 */
    private String reqId;

    /** 协议段：jt808 / bohu / petour / mqtt */
    private String protocol;

    /** 消息类型，主服务用于还原业务对象 */
    private String msgType;

    /** 设备号 */
    private String sn;

    /** 所属租户编码（可选冗余字段，便于消费端校验） */
    private String tenantCode;

    /** 上报毫秒时间戳 */
    private Long timestamp;

    /** 已解析的消息体 */
    private Object body;
}
