package cn.richlee.bhid.common.payload;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * 下行指令执行回执载荷（发布至 {@code bhid/{tenantCode}/up/{productKey}/{deviceSn}} 或 {@code reply} 主题）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceAckPayload {

    /** 对应的下行指令标识 */
    private String reqId;

    /** 操作名，固定为回执 */
    private String opEnum = "ACK_RESULT";

    /** 协议段 */
    private String protocol;

    /** 设备号 */
    private String sn;

    /** 执行结果，字符串指令直接放这里 */
    private String result;

    /** result 是否为 JSON 对象（如升级、Petour 指令回执，缺省为 false） */
    @Getter(AccessLevel.NONE)
    private Boolean resultJson = Boolean.FALSE;

    /** 传输层或执行失败原因 */
    private String ackError;

    /** 回执毫秒时间戳 */
    private Long timestamp;

    public boolean isResultJson() {
        return Boolean.TRUE.equals(resultJson);
    }
}
