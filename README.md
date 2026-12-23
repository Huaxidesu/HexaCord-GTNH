# HexaCord-GTNH

面向 **GTNH 1.7.10** 的 BungeeCord 维护分支，基于 HexagonMC/BungeeCord 最新可用基线 `ff1df603`（`1.19-R0.1-SNAPSHOT`，保留 1.7.x 协议）。本仓库只维护 1.7.10 兼容所需的代理修复，不面向现代版本新功能。

> **上游状态**：原 HexagonMC/BungeeCord 已停止维护，官方建议新项目迁移到 BungeeCord、Waterfall 或 Velocity。本分支仅用于让 1.7.10 服务端继续运行，不适合作为新服或现代版本代理。

## 来源与兼容范围

- 上游链路：md_5/BungeeCord → HexagonMC/BungeeCord（`ff1df603`）→ HexaCord v148 / v237 修补版本 → 本仓库维护分支。
- 保留 1.7.10 协议与基础 Forge 支持；release 134+ 起使用 Sponge 服务端不再需要 SpongePls。
- 仅面向旧版 1.7.10 服务端场景，不承诺修复其他 1.7 原生问题。
- 原 HexagonMC 上游发布页：[HexagonMC/BungeeCord Releases](https://github.com/HexagonMC/BungeeCord/releases)；本仓库发布页：[HexaCord-GTNH Releases](https://github.com/Huaxidesu/HexaCord-GTNH/releases)。

## 补丁清单（本分支特色功能）

以下补丁构成本分支相对上游 HexagonMC/BungeeCord 的核心特色，完整列出、不做压缩；继承自上游修补版本的项目已标注作者 [Imcc](https://gitee.com/Imcc/)。

| 类型 | 涉及模块 / 文件 | 补丁内容与行为 | 解决的问题 / 作用 | 来源 / 作者 |
|---|---|---|---|---|
| 协议健壮性 | `protocol`：`Varint21FrameDecoder` | 删除 `length == 0` 时抛出 `Empty Packet!` 的判断，零长度帧不再在帧解码阶段抛异常，继续交给后续解码流程处理 | 避免空负载帧导致代理解码器异常或连接断开 | 继承自上游修补版本 v148 / v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 协议健壮性 | `protocol`：`MinecraftDecoder` | 仅当 `packetId` 位于 `0..255` 时调用 `createPacket` 查表；超出范围的包 ID 不进入原版包解析，保留为未知/自定义负载继续透传 | 防止异常包或 GTNH 1.7.10 自定义包在包解析阶段触发越界或被误判，提升代理对模组客户端的兼容性 | 继承自上游修补版本 v148 / v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 本地化 | `proxy`：`EncodingResourceBundleControl`、`BungeeCord`、`messages.properties` | 新增 UTF-8 资源包控制类；内置 `messages` 与外部 `messages.properties` 统一按 UTF-8 读取；`already_connected`、`total_players` 两条内置提示改为中文 | 中文提示正常显示，避免不同系统默认编码导致消息乱码 | 继承自上游修补版本 v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 跨服 / 实体同步 | `proxy`：`PacketConstants`、`UserConnection`、`ServerConnector` | 对 1.7.10–1.14.1 切服发送 `DIM1_SWITCH` / `DIM2_SWITCH` 切换包，同时同步服务端与客户端实体 ID，重发 Login 后再发送后端 Respawn；1.15+ 保持上游原逻辑 | 修复旧版跨服时服务端与客户端实体 ID 不同步、切服后地形或实体状态残留、旧世界数据未清理等问题 | 继承自上游修补版本 v148 / v237，作者 [Imcc](https://gitee.com/Imcc/) |
| 登录兼容 | `proxy`：`ServerConnector.connected` | 将 IP 转发登录时初始化的 `Property[] properties` 由 `null` 改为空数组 `new Property[0]`；离线模式没有认证档案时不再读取 `properties.length` | 修复离线模式经代理登录时的属性数组空指针，避免客户端登录阶段被代理踢出；Forge 握手仍可安全追加 FML 属性 | 本仓库维护 |
| 切服路径 | `proxy`：`UserConnection.connectNow` | 服务端下线或踢出重定向到其他子服时，先调用 `sendDimensionSwitch()` 发送切服包，再连接目标后端，不再只设置 `dimensionChange` | 覆盖 `/server` 之外的自动重定向路径，避免重定向切服残留旧世界状态 | 本仓库维护（对照生产 v148 行为补全） |
| 压缩 | `proxy`：`ServerConnector.handle(SetCompression)` | 收到后端 `SetCompression` 时，除更新后端通道外，同时调用 `user.setCompressionThreshold(...)` 同步用户侧阈值 | 避免切服或登录过程中用户侧与后端记录的压缩阈值不一致，导致后续封包压缩/解压异常 | 本仓库维护（对照生产 v148 行为补全） |
| 首次登录维度 | `proxy`：`ServerConnector.handle(Login)` | 1.7.10–1.14.1 首次登录不提前把后端维度写入 `user.dimension`，使首次切服仍先走同维度 Respawn 清理序列；1.15+ 保留上游提前写入逻辑 | 使旧版首次切服的包序列与生产 v148 行为一致，避免首次切换时跳过旧版清理流程 | 本仓库维护（对照生产 v148 行为补全） |
| Forge 握手 | `proxy`：`ForgeServerHandshakeState` | 读取 `data[0]` 前先检查 tag 与负载长度，空负载消息不再数组越界；1.7.10 在 `WAITINGCACK` 收到 `FML\|HS` 的 ACK（`data[0] == -1`）即进入 `COMPLETE`，不再等待单独 `FORGE_REGISTER`；`COMPLETE` 仅由真实 ACK 推进 `DONE`，迟到的 `FORGE_REGISTER` 不会提前消耗最终确认；1.15+ 保持上游逻辑 | 对齐旧版 Forge 1.7.10 真实握手时序，避免 ACK 与注册消息顺序不一致造成握手卡住、提前完成或状态错位 | 本仓库维护（参考社区反馈补丁适配） |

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
