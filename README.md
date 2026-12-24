# bhid-common

BHID 智慧工地平台领域纯契约包（`cn.richlee:bhid-common`），供 `bhid-hub`、`bhid-socket` 及不同 `jrdp-core` 版本的 `bhid-server` 共用。

## 设计原则

1. **零框架运行时绑定**：不依赖 `jrdp-core` 或 Spring，仅使用纯 JDK 25，编译期注解（Jackson Annotations / Jakarta Validation / Lombok）全部声明为 `provided`。
2. **协议只增不删（向后兼容）**：所有跨进程 HTTP / MQTT JSON DTO 均标注 `@JsonIgnoreProperties(ignoreUnknown = true)`，新增字段提供默认值，不删除已有字段。

## 包结构

- `cn.richlee.bhid.common.enums`：设备协议、设备型号、在线状态与 Socket 系统广播事件枚举。
- `cn.richlee.bhid.common.topic`：协议常量与 EMQX Topic 解析/构建器（含 `bhid/$sys/socket/event`）。
- `cn.richlee.bhid.common.payload`：设备上下行、指令回执、上下线状态与系统广播载荷 DTO。
- `cn.richlee.bhid.common.dto`：Hub ⇄ Socket/Server 内部 HTTP 契约 DTO 与统一响应信封。
- `cn.richlee.bhid.common.crypto`：纯 JDK HMAC-SHA256 内部接口签名与常量时间验签工具。
