package cn.richlee.bhid.common.enums;

import java.util.Arrays;

import cn.richlee.bhid.common.topic.BhidProtocolConst;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BHID 设备协议枚举（与历史设备协议编码严格对齐）。
 */
@AllArgsConstructor
@Getter
public enum BhidProtocolEnum {

    AEP_OVIPHONE(1, "欧孚AEP", null, false, true, false, false, (byte) 0x0),
    OEM_PETOUR(2, "影途手表", BhidProtocolConst.PROTOCOL_PETOUR, true, false, false, false, (byte) '['),
    JT808_JMS(3, "嘉美仕P3", BhidProtocolConst.PROTOCOL_JT808, true, false, true, true, (byte) 0x7e),
    BOHU_SENTRY(4, "博湖哨兵", BhidProtocolConst.PROTOCOL_BOHU, true, false, true, false, (byte) 0x5e),
    BOHU_TRAIN_DETECTOR(5, "列车雷达哨", BhidProtocolConst.PROTOCOL_BOHU, true, false, true, false, (byte) 0x10),
    HIKVISION_MONITOR(6, "海康监控", null, true, false, true, false, (byte) 0x0),
    FACE_GATE(7, "人脸门禁", null, true, false, true, false, (byte) 0x0),
    BOHU_WATCH(8, "博湖手表", BhidProtocolConst.PROTOCOL_MQTT, false, false, true, false, (byte) 0x0),
    ;

    /** 协议编码 */
    private final int code;
    /** 协议名称 */
    private final String name;
    /** 对应 EMQX 协议段（非 MQTT/Socket 转发协议可为 null） */
    private final String mqttProtocol;
    /** 是否 Socket 通信 */
    private final boolean socket;
    /** 是否电信 AEP 平台 */
    private final boolean aep;
    /** 是否支持 TTS */
    private final boolean tts;
    /** 是否支持考勤打卡 */
    private final boolean attendance;
    /** 协议首字节标识（0 表示不能靠首字节区分） */
    private final byte symbol;

    public static BhidProtocolEnum getByCode(int code) {
        return Arrays.stream(values())
                .filter(item -> item.code == code)
                .findFirst()
                .orElse(null);
    }
}
