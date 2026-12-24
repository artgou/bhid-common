package cn.richlee.bhid.common.enums;

import java.util.Arrays;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备在线状态枚举。
 */
@AllArgsConstructor
@Getter
public enum BhidDeviceOnlineEnum {

    UNKNOWN(0, "未知"),
    ONLINE(1, "上线"),
    OFFLINE(2, "下线"),
    ;

    private final int code;
    private final String name;

    public static BhidDeviceOnlineEnum getByCode(int code) {
        return Arrays.stream(values())
                .filter(item -> item.code == code)
                .findFirst()
                .orElse(UNKNOWN);
    }
}
