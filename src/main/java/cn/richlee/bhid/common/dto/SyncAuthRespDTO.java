package cn.richlee.bhid.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 300ms 强同步实时鉴权响应 DTO（Server ➔ Hub ➔ Socket）。
 *
 * <p>{@code allowed} 字段采用包装类型 {@link Boolean}（缺省 {@code false}），反序列化支持缺省与 {@code null}
 * 而不触发 Jackson 3 原始类型空值异常，{@link #isAllowed()} 统一按 fail-closed 返回 {@code boolean}。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SyncAuthRespDTO {

    /** 是否允许放行（缺省为 false，fail-closed） */
    @Getter(AccessLevel.NONE)
    private Boolean allowed = Boolean.FALSE;

    /** 放行/拒绝提示信息 */
    private String message;

    /** 原始下游响应体（可选，供协议层透传） */
    private String rawBody;

    /** 匹配到的人员 ID（可选） */
    private Long personId;

    /** 匹配到的人员姓名（可选） */
    private String personName;

    public boolean isAllowed() {
        return Boolean.TRUE.equals(allowed);
    }

    public static SyncAuthRespDTO allow(String rawBody) {
        return new SyncAuthRespDTO(Boolean.TRUE, "ok", rawBody, null, null);
    }

    public static SyncAuthRespDTO deny(String message, String rawBody) {
        return new SyncAuthRespDTO(Boolean.FALSE, message, rawBody, null, null);
    }
}
