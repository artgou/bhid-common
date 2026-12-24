package cn.richlee.bhid.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * Hub ➔ Server 设备台账同步响应 DTO。
 *
 * <p>{@code synced} 字段采用包装类型 {@link Boolean}（缺省 {@code false}），反序列化支持缺省与 {@code null}
 * 而不触发 Jackson 3 原始类型空值异常，{@link #isSynced()} 统一返回 {@code boolean}。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DeviceSyncRespDTO {

    /** 同步事件 ID */
    private String eventId;

    /** 设备号 */
    private String deviceSn;

    /** 是否同步成功（缺省为 false） */
    @Getter(AccessLevel.NONE)
    private Boolean synced = Boolean.FALSE;

    /** 说明信息 */
    private String message;

    public boolean isSynced() {
        return Boolean.TRUE.equals(synced);
    }

    public static DeviceSyncRespDTO success(String eventId, String deviceSn) {
        return new DeviceSyncRespDTO(eventId, deviceSn, Boolean.TRUE, "ok");
    }

    public static DeviceSyncRespDTO failure(String eventId, String deviceSn, String message) {
        return new DeviceSyncRespDTO(eventId, deviceSn, Boolean.FALSE, message);
    }
}
