package cn.richlee.bhid.common.enums;

import java.util.Arrays;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BHID 设备型号枚举（统一 bhid-hub / bhid-socket / bhid-server 的设备型号编码）。
 */
@AllArgsConstructor
@Getter
public enum BhidDeviceModelEnum {

    UNKNOWN(0, "未知", null, (byte) 0x0),
    OVI_G628(1, "徽章G628", BhidProtocolEnum.AEP_OVIPHONE, (byte) 0x0),
    OVI_G805(2, "工牌G805", BhidProtocolEnum.AEP_OVIPHONE, (byte) 0x0),
    OVI_G2315(3, "手环G2315+", BhidProtocolEnum.AEP_OVIPHONE, (byte) 0x0),
    PETOUR_A67(4, "手表A67", BhidProtocolEnum.OEM_PETOUR, (byte) '['),
    JMS_P3(5, "工牌P3", BhidProtocolEnum.JT808_JMS, (byte) 0x7e),
    BOHU_SENTRY(6, "安防哨兵", BhidProtocolEnum.BOHU_SENTRY, (byte) 0x5e),
    BOHU_TRAIN_DETECTOR(7, "列车雷达哨", BhidProtocolEnum.BOHU_TRAIN_DETECTOR, (byte) 0x10),
    MONITOR_HIKVISION(8, "海康监控", BhidProtocolEnum.HIKVISION_MONITOR, (byte) 0x0),
    FACE_GATE(9, "人脸门禁", BhidProtocolEnum.FACE_GATE, (byte) 0x0),
    HELMET(10, "视频安全帽", null, (byte) 0x0),
    HAT(11, "智能安全帽", null, (byte) 0x0),
    CRANE(12, "汽车吊机", null, (byte) 0x0),
    TRIPWIRE(13, "防侵线设备", null, (byte) 0x0),
    BOHU_WATCH(14, "物联手表", BhidProtocolEnum.BOHU_WATCH, (byte) 0x0),
    ;

    private final int code;
    private final String name;
    private final BhidProtocolEnum protocol;
    private final byte symbol;

    public static BhidDeviceModelEnum getByCode(int code) {
        return Arrays.stream(values())
                .filter(item -> item.code == code)
                .findFirst()
                .orElse(null);
    }

    public String mqttProtocol() {
        return protocol == null ? null : protocol.getMqttProtocol();
    }
}
