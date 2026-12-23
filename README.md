## HexaCord-GTNH 补丁清单

本仓库在 HexagonMC/BungeeCord 基线 `ff1df603` 上维护 GTNH 1.7.10 兼容补丁，主要涉及代理登录、切服、实体同步与协议健壮性。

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

---

Note: This project is no longer maintained! Please switch to BungeeCord, Waterfall or Velocity!


BungeeCord for 1.7/1.8/1.9/1.10/1.11/1.12/1.13/1.14/1.15/1.16/1.17/1.18/1.19
==========
[![Build Status](https://travis-ci.org/HexagonMC/BungeeCord.svg?branch=master)](https://travis-ci.org/HexagonMC/BungeeCord)

This is a fork of md_5's BungeeCord  
https://www.spigotmc.org/threads/1-8-1-9-bungeecord.392/

This version reimplements Minecraft 1.7.10 and basic 1.7.10 Forge support.

Since release 134+, SpongePls is no longer needed when using Sponge-servers within your network!

IMPORTANT: We WON'T fix any 1.7 bugs. 
This fork is designed for keeping your old servers in your network, until your modpacks are available for more recent mc versions.
Most of them are, so get rid of 1.7 fast and move to newer modpacks asap.

PLEASE: Only use this fork if really needed.(1.7 legacy servers.) If you dont need 1.7 or Sponge support, grab original BungeeCord. Link is above.


### Security warning

As your Minecraft servers have to run without authentication (online-mode=false) for BungeeCord to work, this poses a new security risk. Users may connect to your servers directly, under any username they wish to use. The kick "If you wish to use IP forwarding, please enable it in your BungeeCord config as well!" does not protect your Spigot servers.

To combat this, you need to restrict access to these servers for example with a firewall (please see [firewall guide](https://www.spigotmc.org/wiki/firewall-guide/)).


This version is maintained by https://hexagonmc.eu

### Releases can be downloaded here: [Releases](https://github.com/HexagonMC/BungeeCord/releases)
```
Modules are automatically downloaded from the releases page.
```
