# HexaCord-GTNH

面向 **GTNH 1.7.10** 的 BungeeCord 维护分支，基于 HexagonMC/BungeeCord 最新可用基线 `ff1df603`（`1.19-R0.1-SNAPSHOT`，保留 1.7.x 协议）。本仓库只维护 1.7.10 兼容所需的代理修复，不面向现代版本新功能。

> **上游状态**：原 HexagonMC/BungeeCord 已停止维护，官方建议新项目迁移到 BungeeCord、Waterfall 或 Velocity。本分支仅用于让 1.7.10 服务端继续运行，不适合作为新服或现代版本代理。

## 来源与兼容范围

- 上游链路：md_5/BungeeCord → HexagonMC/BungeeCord（`ff1df603`）→ HexaCord v148 / v237 修补版本 → 本仓库维护分支。
- 保留 1.7.10 协议与基础 Forge 支持；release 134+ 起使用 Sponge 服务端不再需要 SpongePls。
- 仅面向旧版 1.7.10 服务端场景，不承诺修复其他 1.7 原生问题。
- 原 HexagonMC 上游发布页：[HexagonMC/BungeeCord Releases](https://github.com/HexagonMC/BungeeCord/releases)；本仓库发布页：[HexaCord-GTNH Releases](https://github.com/Huaxidesu/HexaCord-GTNH/releases)。

## 补丁清单

| 类型 | 补丁内容 | 作用 | 来源 / 作者 |
|---|---|---|---|
| 协议健壮性 | 空包容忍（`Varint21FrameDecoder`） | 删除 `length == 0` 抛 `Empty Packet!` 的判断，避免空帧导致代理断线 | 继承自上游修补版本 v148 / v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 协议健壮性 | 包 ID 边界防护（`MinecraftDecoder`） | 仅对合法范围包 ID 调用 `createPacket`，避免异常包或自定义包导致代理异常 | 继承自上游修补版本 v148 / v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 本地化 | 消息资源 UTF-8 与中文内置提示（`EncodingResourceBundleControl`、`BungeeCord`、`messages.properties`） | 中文提示正常显示，外部与内置消息资源按 UTF-8 加载 | 继承自上游修补版本 v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 跨服 / 实体同步 | 旧版切服包序列与实体 ID 同步（`PacketConstants`、`UserConnection`、`ServerConnector`） | 1.7.10–1.14.1 切服时发送 DIM1/DIM2 切换包、同步服务端与客户端实体 ID 并重发 Login，避免地形或实体状态异常 | 继承自上游修补版本 v148 / v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 登录兼容 | 离线模式属性数组修复（`ServerConnector`） | `profile` 为空时使用空数组，避免 IP 转发离线模式读取 `properties.length` 抛空指针导致登录被踢 | 本仓库维护 |
| 切服路径 | `connectNow` 切服包补全（`UserConnection`） | 服务端下线或踢出重定向时先发送切服包再连接，避免残留旧世界状态 | 本仓库维护（对照生产 v148 行为补全） |
| 压缩 | `SetCompression` 阈值同步（`ServerConnector`） | 同时更新用户侧与后端通道压缩阈值，避免切服后压缩状态不一致 | 本仓库维护（对照生产 v148 行为补全） |
| 首次登录维度 | 旧版首次登录不提前写入 `user.dimension`（`ServerConnector`） | 使首次切服先走同维度 Respawn 清理序列，与生产 v148 一致；1.15+ 保持上游逻辑 | 本仓库维护（对照生产 v148 行为补全） |
| Forge 握手 | 旧版 Forge 1.7.10 握手状态机修正（`ForgeServerHandshakeState`） | 空负载安全处理；1.7.10 以 FML 握手 ACK 推进 `COMPLETE`；`COMPLETE` 仅由真实 ACK 推进 `DONE`，避免 ACK 与 `FORGE_REGISTER` 时序错位 | 本仓库维护（参考社区反馈补丁适配） |

## 构建

环境：JDK 8 + Maven。

```bash
mvn -B -DskipTests -Dcheckstyle.skip=true -Dmaven.javadoc.skip=true clean package
```

- 核心产物：`bootstrap/target/BungeeCord.jar`。
- 内置模块：`module/*/target/*.jar`，部署时需与核心来自同一次构建并复制到 BC 的 `modules/`。
- GTNH 1.7.10 部署配置：`forge_support: true`、`registered_plugin_channels_limit: 4096`；同时保持 `ip_forward` 与后端 `online-mode` 匹配。
- 上游模块原由 Releases 页面提供；本仓库部署请以同次构建的 `module/*/target/*.jar` 为准。

## 安全提示

服务端需设置 `online-mode=false` 才能配合 BungeeCord 使用，这会带来绕过代理直连、冒充用户名的风险。必须用防火墙或网络策略禁止公网直接访问后端游戏端口，仅允许 BC 访问；不要依赖“IP forwarding”踢出提示作为安全防护。参见 [SpigotMC 防火墙指南](https://www.spigotmc.org/wiki/firewall-guide/)。

## 许可与分发

- 本仓库沿用上游 [LICENSE](LICENSE)：md_5 的 Modified BSD 3-Clause（2012）。
- 允许源码与二进制再分发，但必须保留版权声明、条件列表与免责声明。编译产物已内置 `META-INF/LICENSE-BungeeCord.txt`（本 `LICENSE` 全文），Release 同时提供 `LICENSE` 附件；JAR 内 `META-INF/LICENSE`、`META-INF/NOTICE` 等为第三方依赖声明，发布时请一并保留。
- 许可证限制：未经作者书面许可，不得将本软件用于商业软件托管服务。
