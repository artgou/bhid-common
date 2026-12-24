package cn.richlee.bhid.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Hub ➔ Socket 设备路由查询响应 DTO（{@code GET /internal-api/hub/route/{deviceSn}}）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceRouteDTO {

    /** 设备唯一序列号 */
    private String deviceSn;

    /** 所属租户编码（如 tenantA） */
    private String tenantCode;

    /** 目标租户业务库租户 ID（可选，供多租户混部集群识别） */
    private Long tenantId;

    /** 产品/协议段（如 jt808 / bohu / petour / mqtt） */
    private String productKey;

    /** 设备型号编码（见 {@code BhidDeviceModelEnum}） */
    private Integer modelCode;

    /** 目标租户集群服务根地址（可选） */
    private String targetBaseUrl;

    /** 路由是否启用 */
    private Boolean enabled = Boolean.TRUE;

    /** 路由版本号（单调递增，防乱序覆盖） */
    private Long version = 1L;

    /** 更新毫秒时间戳 */
    private Long updatedAt;
}
