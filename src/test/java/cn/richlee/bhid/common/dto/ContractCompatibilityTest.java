package cn.richlee.bhid.common.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import cn.richlee.bhid.common.enums.BhidSocketEventTypeEnum;
import cn.richlee.bhid.common.payload.DeviceAckPayload;
import cn.richlee.bhid.common.payload.DeviceDownPayload;
import cn.richlee.bhid.common.payload.DeviceStatusPayload;
import cn.richlee.bhid.common.payload.DeviceUpPayload;
import cn.richlee.bhid.common.payload.SocketSysEventPayload;

class ContractCompatibilityTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void ignoresUnknownFieldsForForwardBackwardCompatibility() throws Exception {
        DeviceRouteDTO route = objectMapper.readValue(
                "{\"deviceSn\":\"SN100\",\"tenantCode\":\"tenantA\",\"futureField\":\"v2\"}",
                DeviceRouteDTO.class);
        assertEquals("SN100", route.getDeviceSn());
        assertEquals("tenantA", route.getTenantCode());
        assertTrue(route.getEnabled());

        SocketSysEventPayload event = objectMapper.readValue(
                "{\"eventId\":\"e1\",\"eventType\":\"ROUTE_UPDATED\",\"deviceSn\":\"SN100\",\"newTenantCode\":\"tenantB\",\"extraV2\":123}",
                SocketSysEventPayload.class);
        assertEquals(BhidSocketEventTypeEnum.ROUTE_UPDATED, event.getEventType());
        assertEquals("tenantB", event.getNewTenantCode());

        DeviceUpPayload up = objectMapper.readValue("{\"sn\":\"SN100\",\"unknownNewField\":true}", DeviceUpPayload.class);
        assertEquals("UP", up.getOpEnum());
        assertEquals("SN100", up.getSn());

        DeviceDownPayload down = objectMapper.readValue("{\"sn\":\"SN100\",\"opEnum\":\"TTS\",\"v2\":1}", DeviceDownPayload.class);
        assertEquals("TTS", down.getOpEnum());

        DeviceAckPayload ack = objectMapper.readValue("{\"sn\":\"SN100\",\"result\":\"OK\",\"v2\":1}", DeviceAckPayload.class);
        assertEquals("ACK_RESULT", ack.getOpEnum());

        DeviceStatusPayload status = objectMapper.readValue("{\"sn\":\"SN100\",\"online\":true,\"v2\":1}", DeviceStatusPayload.class);
        assertTrue(status.getOnline());

        SyncAuthRespDTO authResp = objectMapper.readValue("{\"allowed\":true,\"message\":\"ok\",\"v2\":1}", SyncAuthRespDTO.class);
        assertTrue(authResp.isAllowed());

        DeviceSyncRespDTO syncResp = objectMapper.readValue("{\"eventId\":\"e1\",\"deviceSn\":\"SN100\",\"synced\":true,\"v2\":1}", DeviceSyncRespDTO.class);
        assertTrue(syncResp.isSynced());

        InternalApiResult<?> apiResult = InternalApiResult.ok("done");
        assertTrue(apiResult.isSuccess());
        assertFalse(InternalApiResult.fail(500, "err").isSuccess());
    }

    @Test
    void preservesLegacyStatusEnvelopeAndSupportsRollingUpgrade() throws Exception {
        // 旧版 SocketUpPayload 风格状态 JSON ➔ 新 DeviceStatusPayload
        String legacyJson =
                "{\"opEnum\":\"UP\",\"protocol\":\"bohu\",\"msgType\":\"BizOnline\",\"sn\":\"SN200\",\"body\":{\"hdMsgId\":\"B_ONLINE\",\"hdTerminalSn\":\"SN200\"}}";
        DeviceStatusPayload fromLegacy = objectMapper.readValue(legacyJson, DeviceStatusPayload.class);
        assertEquals("UP", fromLegacy.getOpEnum());
        assertEquals("bohu", fromLegacy.getProtocol());
        assertEquals("BizOnline", fromLegacy.getMsgType());
        assertEquals("SN200", fromLegacy.getSn());
        assertNotNull(fromLegacy.getBody());
        assertNull(fromLegacy.getOnline());

        // 新版 DeviceStatusPayload 同时携带旧信封 + 新字段 ➔ 既能被新版也能被旧版消费
        DeviceStatusPayload dual = new DeviceStatusPayload()
                .setProtocol("bohu")
                .setMsgType("BizOnline")
                .setSn("SN200")
                .setTenantCode("tenantA")
                .setOnline(true)
                .setBody(java.util.Map.of("hdMsgId", "B_ONLINE", "hdTerminalSn", "SN200"));
        String dualJson = objectMapper.writeValueAsString(dual);
        DeviceUpPayload asLegacyUp = objectMapper.readValue(dualJson, DeviceUpPayload.class);
        assertEquals("UP", asLegacyUp.getOpEnum());
        assertEquals("BizOnline", asLegacyUp.getMsgType());
        assertEquals("SN200", asLegacyUp.getSn());
        assertNotNull(asLegacyUp.getBody());
    }

    @Test
    void degradesUnknownSocketEventEnumAndHandlesOmittedBooleansUnderStrictPrimitiveRules() throws Exception {
        // 模拟 Jackson 3 默认开启 FAIL_ON_NULL_FOR_PRIMITIVES
        ObjectMapper strictMapper = new ObjectMapper()
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);

        // 未知事件枚举安全降级为 UNKNOWN，缺失事件类型为 null
        SocketSysEventPayload unknownEvent = strictMapper.readValue(
                "{\"eventId\":\"e2\",\"eventType\":\"FUTURE_EVENT_V2\",\"deviceSn\":\"SN100\"}",
                SocketSysEventPayload.class);
        assertEquals(BhidSocketEventTypeEnum.UNKNOWN, unknownEvent.getEventType());
        assertFalse(unknownEvent.getEventType().isKnown());

        SocketSysEventPayload missingEvent = strictMapper.readValue(
                "{\"eventId\":\"e3\",\"deviceSn\":\"SN100\"}",
                SocketSysEventPayload.class);
        assertNull(missingEvent.getEventType());

        // 缺省或 null 布尔字段在严格模式下均安全回落为 false（fail-closed）
        SyncAuthRespDTO omittedAuth = strictMapper.readValue("{\"message\":\"timeout\"}", SyncAuthRespDTO.class);
        assertFalse(omittedAuth.isAllowed());
        SyncAuthRespDTO nullAuth = strictMapper.readValue("{\"allowed\":null}", SyncAuthRespDTO.class);
        assertFalse(nullAuth.isAllowed());

        DeviceSyncRespDTO omittedSync = strictMapper.readValue("{\"eventId\":\"e1\"}", DeviceSyncRespDTO.class);
        assertFalse(omittedSync.isSynced());
        DeviceSyncRespDTO nullSync = strictMapper.readValue("{\"synced\":null}", DeviceSyncRespDTO.class);
        assertFalse(nullSync.isSynced());

        DeviceAckPayload omittedAck = strictMapper.readValue("{\"sn\":\"SN100\"}", DeviceAckPayload.class);
        assertFalse(omittedAck.isResultJson());
        DeviceAckPayload nullAck = strictMapper.readValue("{\"resultJson\":null}", DeviceAckPayload.class);
        assertFalse(nullAck.isResultJson());
    }

    @Test
    void validatesTenantClusterRouteTargets() {
        TenantClusterRouteDTO valid = new TenantClusterRouteDTO()
                .setTenantCode("tenantA")
                .setTargetBaseUrl("https://tenantA.gzbohu.com")
                .setForwardPrefix("/webhook");
        assertTrue(valid.isForwardTargetValid());

        TenantClusterRouteDTO invalidScheme = new TenantClusterRouteDTO()
                .setTenantCode("tenantA")
                .setTargetBaseUrl("ftp://tenantA.gzbohu.com");
        assertFalse(invalidScheme.isForwardTargetValid());

        TenantClusterRouteDTO traversal = new TenantClusterRouteDTO()
                .setTenantCode("tenantA")
                .setTargetBaseUrl("https://tenantA.gzbohu.com")
                .setForwardPrefix("/../admin");
        assertFalse(traversal.isForwardTargetValid());
    }
}
