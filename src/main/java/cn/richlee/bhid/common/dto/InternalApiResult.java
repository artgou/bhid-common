package cn.richlee.bhid.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 跨服务内部 HTTP 接口统一响应信封（零框架依赖，兼容 {@code jrdp-core} 的 {@code code=0} 语义）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InternalApiResult<T> {

    public static final int CODE_SUCCESS = 0;

    private Integer code;
    private String msg;
    private T data;

    public static <T> InternalApiResult<T> ok(T data) {
        return new InternalApiResult<>(CODE_SUCCESS, "", data);
    }

    public static <T> InternalApiResult<T> fail(int code, String msg) {
        return new InternalApiResult<>(code, msg, null);
    }

    @JsonIgnore
    public boolean isSuccess() {
        return Integer.valueOf(CODE_SUCCESS).equals(code);
    }
}
