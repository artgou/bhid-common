package cn.richlee.bhid.common.dto;

import java.net.URI;
import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 租户集群路由目标 DTO（用于 Hub 集群注册表及 Webhook/同步鉴权转发目标校验）。
 */
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TenantClusterRouteDTO {

    /** 租户编码（如 tenantA / tenantB） */
    @NotBlank(message = "tenantCode 不能为空")
    private String tenantCode;

    /** 目标租户服务根地址（如 https://tenantA.gzbohu.com 或 http://10.0.0.12:48080） */
    @NotBlank(message = "targetBaseUrl 不能为空")
    private String targetBaseUrl;

    /** 可选转发路径前缀（默认空） */
    private String forwardPrefix = "";

    /** 是否启用 */
    private Boolean enabled = Boolean.TRUE;

    @AssertTrue(message = "转发目标需为有效的 HTTP(S) 服务地址和路径前缀")
    @JsonIgnore
    public boolean isForwardTargetValid() {
        try {
            URI base = URI.create(targetBaseUrl == null ? "" : targetBaseUrl.trim());
            String prefix = forwardPrefix == null ? "" : forwardPrefix.trim();
            URI prefixUri = URI.create(prefix.isEmpty() ? "" : "/" + prefix.replaceFirst("^/+", ""));
            return ("http".equalsIgnoreCase(base.getScheme()) || "https".equalsIgnoreCase(base.getScheme()))
                    && base.getHost() != null
                    && base.getUserInfo() == null
                    && base.getPort() <= 65535
                    && base.getRawQuery() == null
                    && base.getRawFragment() == null
                    && prefixUri.getRawQuery() == null
                    && prefixUri.getRawFragment() == null
                    && isAllowedPath(base.getPath())
                    && isAllowedPath(prefixUri.getPath());
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public static boolean isAllowedPath(String path) {
        return path != null
                && path.indexOf('\\') < 0
                && path.chars().noneMatch(Character::isISOControl)
                && Arrays.stream(path.split("/", -1)).noneMatch(part -> ".".equals(part) || "..".equals(part));
    }
}
