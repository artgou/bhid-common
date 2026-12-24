package cn.richlee.bhid.common.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import cn.richlee.bhid.common.topic.BhidProtocolConst;

class BhidEnumsTest {

    @Test
    void mapsDeviceModelsAndProtocolsConsistently() {
        assertEquals(BhidDeviceModelEnum.JMS_P3, BhidDeviceModelEnum.getByCode(5));
        assertEquals(BhidProtocolConst.PROTOCOL_JT808, BhidDeviceModelEnum.JMS_P3.mqttProtocol());
        assertEquals(BhidProtocolConst.PROTOCOL_BOHU, BhidDeviceModelEnum.BOHU_SENTRY.mqttProtocol());
        assertEquals(BhidProtocolConst.PROTOCOL_PETOUR, BhidDeviceModelEnum.PETOUR_A67.mqttProtocol());
        assertEquals(BhidProtocolConst.PROTOCOL_MQTT, BhidDeviceModelEnum.BOHU_WATCH.mqttProtocol());
        assertNull(BhidDeviceModelEnum.UNKNOWN.mqttProtocol());
        assertNull(BhidDeviceModelEnum.getByCode(999));

        assertEquals(BhidProtocolEnum.BOHU_SENTRY, BhidProtocolEnum.getByCode(4));
        assertNull(BhidProtocolEnum.getByCode(999));

        assertEquals(BhidDeviceOnlineEnum.ONLINE, BhidDeviceOnlineEnum.getByCode(1));
        assertEquals(BhidDeviceOnlineEnum.OFFLINE, BhidDeviceOnlineEnum.getByCode(2));
        assertEquals(BhidDeviceOnlineEnum.UNKNOWN, BhidDeviceOnlineEnum.getByCode(99));
    }
}
