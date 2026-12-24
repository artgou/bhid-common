package cn.richlee.bhid.common.topic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class BhidMqttTopicTest {

    @Test
    void buildsAndParsesStandardTopics() {
        BhidMqttTopic up = BhidMqttTopic.up("tenantA", BhidProtocolConst.PROTOCOL_JT808, "SN001");
        assertEquals("bhid/tenantA/up/jt808/SN001", up.value());
        assertEquals(Optional.of(up), BhidMqttTopic.parse(up.value()));

        BhidMqttTopic down = BhidMqttTopic.down("tenantA", BhidProtocolConst.PROTOCOL_BOHU, "SN002");
        assertEquals("bhid/tenantA/down/bohu/SN002", down.value());
        assertEquals(Optional.of(down), BhidMqttTopic.parse(down.value()));

        BhidMqttTopic status = BhidMqttTopic.status("tenantA", BhidProtocolConst.PROTOCOL_PETOUR, "SN003");
        assertEquals("bhid/tenantA/status/petour/SN003", status.value());
        assertEquals(Optional.of(status), BhidMqttTopic.parse(status.value()));

        BhidMqttTopic reply = BhidMqttTopic.reply("tenantA", BhidProtocolConst.PROTOCOL_JT808, "SN001", "req-42");
        assertEquals("bhid/tenantA/reply/jt808/SN001/req-42", reply.value());
        assertEquals(Optional.of(reply), BhidMqttTopic.parse(reply.value()));

        assertEquals("bhid/$sys/socket/event", BhidMqttTopic.SYS_SOCKET_EVENT);
    }

    @Test
    void rejectsInvalidSegmentsAndMalformedTopics() {
        assertThrows(
                IllegalArgumentException.class,
                () -> BhidMqttTopic.up("tenant+A", BhidProtocolConst.PROTOCOL_JT808, "SN001"));
        assertThrows(
                IllegalArgumentException.class,
                () -> BhidMqttTopic.down("tenantA", "bohu/#", "SN001"));
        assertThrows(
                IllegalArgumentException.class,
                () -> new BhidMqttTopic("tenantA", BhidMqttTopic.Direction.UP, "jt808", "SN001", "extra"));
        assertThrows(
                IllegalArgumentException.class,
                () -> new BhidMqttTopic("tenantA", BhidMqttTopic.Direction.REPLY, "jt808", "SN001", null));

        assertTrue(BhidMqttTopic.parse(null).isEmpty());
        assertTrue(BhidMqttTopic.parse("other/tenantA/up/jt808/SN001").isEmpty());
        assertTrue(BhidMqttTopic.parse("bhid/tenantA/unknown/jt808/SN001").isEmpty());
        assertTrue(BhidMqttTopic.parse("bhid/tenantA/up/jt808/SN001/extra").isEmpty());
        assertTrue(BhidMqttTopic.parse("bhid/tenantA/reply/jt808/SN001").isEmpty());
        assertFalse(BhidMqttTopic.isSegment("bad segment"));
        assertFalse(BhidMqttTopic.isSegment("bad\nsegment"));
    }
}
