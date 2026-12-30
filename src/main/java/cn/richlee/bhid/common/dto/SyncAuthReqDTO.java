package cn.richlee.bhid.common.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 300ms 强同步实时鉴权请求 DTO（Socket ➔ Hub ➔ Server，如闸机/人脸通行）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SyncAuthReqDTO {

    /** 请求追踪 ID */
    private String reqId;

    /** 设备号 */
    @NotBlank(message = "deviceSn 不能为空")
    private String deviceSn;

    /** 所属租户编码（Socket 若已命中缓存可透传，Hub 仍以权威台账为准） */
    private String tenantCode;

    /** Hub 根据设备台账填充，旧版请求可能缺失。 */
    private Long tenantId;

    /** 协议段 */
    private String protocol;

    /** 鉴权类型（如 FACE_GATE / ACCESS_CARD / QR_CODE） */
    private String authType;

    /** 凭证内容（如人脸特征 ID、卡号、二维码） */
    private String credential;

    /** 触发毫秒时间戳 */
    private Long timestamp;

    /** 扩展字段 */
    private Map<String, Object> ext;
}
