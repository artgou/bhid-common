package cn.richlee.bhid.common.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Hub ➔ Server 设备台账同步请求 DTO（设备分配 / 更新 / 解绑）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceSyncReqDTO {

    public static final String ACTION_ASSIGN = "ASSIGN";
    public static final String ACTION_UPDATE = "UPDATE";
    public static final String ACTION_UNBIND = "UNBIND";

    /** 同步事件唯一 ID（用于 Server 幂等处理） */
    @NotBlank(message = "eventId 不能为空")
    private String eventId;

    /** 同步动作：ASSIGN / UPDATE / UNBIND */
    @NotBlank(message = "action 不能为空")
    private String action;

    /** 设备唯一序列号 */
    @NotBlank(message = "deviceSn 不能为空")
    private String deviceSn;

    /** 目标租户编码 */
    @NotBlank(message = "tenantCode 不能为空")
    private String tenantCode;

    /** 目标租户 ID（多租户混部集群必填） */
    private Long tenantId;

    /** 设备名称 */
    private String deviceName;

    /** 设备型号编码（见 {@code BhidDeviceModelEnum}） */
    private Integer modelCode;

    /** 产品/协议段 */
    private String productKey;

    /** 外部平台设备 ID（如电信 AEP / 海康云设备 ID） */
    private String externalDeviceId;

    /** Hub 台账版本号 */
    private Long version = 1L;

    /** 同步发起毫秒时间戳 */
    private Long timestamp;

    /** 扩展属性 */
    private Map<String, Object> ext;
}
