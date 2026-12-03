# LifeMate

> 基于 Spring Boot 的本地生活服务平台，覆盖商铺、优惠券、秒杀订单、博客与关注关系，并围绕高并发场景记录缓存、限流和异步下单的设计取舍。

[![Version](https://img.shields.io/badge/version-0.0.1--SNAPSHOT-2563eb?style=flat-square&labelColor=555)](pom.xml)
[![Java](https://img.shields.io/badge/Java-8%2B-007396?style=flat-square&labelColor=555)](pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.3.12-6DB33F?style=flat-square&labelColor=555)](pom.xml)
[![Redis and RocketMQ](https://img.shields.io/badge/Redis-RocketMQ-DC382D?style=flat-square&labelColor=555)](src/main/java/com/lifemate/service/impl/VoucherOrderServiceImpl.java)
[![License](https://img.shields.io/badge/License-MIT-22c55e?style=flat-square&labelColor=555)](LICENSE)

**快速入口**：[核心功能](#核心功能) · [快速开始](#快速开始) · [设计复盘](#设计复盘) · [许可证](#许可证)

## 项目简介

LifeMate 是一个类“大众点评”的本地生活服务平台。仓库既包含 Spring Boot 后端实现，也保留了开发过程中遇到的高并发问题与方案复盘。

业务逻辑参考经典点评系统，当前代码覆盖商铺查询、附近商户、优惠券秒杀、订单支付与超时关闭、博客点赞和关注关系等模块。秒杀链路使用 Redis、Lua 与 RocketMQ，将下单资格判断和数据库落单拆开处理。

## 核心功能

| 能力 | 说明 |
|---|---|
| 商铺与附近查询 | 支持商铺分页、详情、更新，以及基于 Redis GEO 的 5 公里范围查询 |
| 优惠券秒杀 | 通过 Redis + Lua 原子完成库存判断、一人一单校验和库存扣减 |
| 异步下单 | 秒杀资格通过后写入事务 outbox，由 RocketMQ 异步落单 |
| 订单生命周期 | 支持延迟消息超时关单，并用乐观锁处理订单状态流转 |
| 缓存治理 | 逻辑过期缓解热点 Key 击穿，冷启动回源数据库，删除失败时由 MQ 补偿 |
| 限流与风控 | 基于 Redis ZSet 的滑动窗口限流，支持全局、用户和 IP 维度 |
| 博客与关注 | 支持点赞、关注、共同关注、Feed 流和滚动分页；数据库唯一约束保证并发一致 |

## 快速开始

### 环境要求

| 项目 | 要求 |
|---|---|
| JDK | Java 8 或更高版本 |
| 构建工具 | Maven 3.6+ |
| 数据库 | MySQL 8 |
| 缓存 | Redis |
| 消息队列 | RocketMQ |

### 启动步骤

1. 克隆仓库并进入项目目录。

   ```bash
   git clone https://github.com/foorgange/LifeMate.git
   cd LifeMate
   ```

2. 创建空的 MySQL 数据库，并导入初始化脚本。脚本包含 `DROP TABLE`，只能用于空库。

   ```bash
   mysql -u '<database-user>' -p lifemate < src/main/resources/db/lifemate.sql
   ```

3. 修改 `src/main/resources/application.yaml` 中的数据源、Redis 和 RocketMQ 配置。数据库密码通过环境变量 `DB_PASSWORD` 注入，启动前先设置本地值。

   ```bash
   export DB_PASSWORD='<your-database-password>'
   ```

   部署前按需修改数据库连接地址和用户名，不要把真实凭据提交到仓库。管理写接口需要在 `LIFEMATE_ADMIN_USER_IDS` 中配置逗号分隔的用户 ID；上传目录通过 `LIFEMATE_UPLOAD_DIR` 配置。

4. 启动 MySQL、Redis 和 RocketMQ，然后构建项目。

   ```bash
   mvn clean package
   ```

5. 运行打包后的应用。

   ```bash
   java -jar target/lifemate-0.0.1-SNAPSHOT.jar
   ```

   默认服务地址为 `http://localhost:8081`，实际端口以 `application.yaml` 为准。

### 认证与权限

- 商铺、优惠券和分类的公开 GET 接口无需登录。
- 店铺、优惠券和上传的写操作仅允许 `LIFEMATE_ADMIN_USER_IDS` 中的管理员调用。
- 上传仅接受 PNG、JPG、JPEG 或 GIF，删除使用 `DELETE /upload/blog?name=...`。
- 验证码登录成功后立即消费验证码；登出会删除当前 Redis token。
- 支付回调尚未接入真实渠道，因此不提供公开的“标记已支付”入口。

### 测试

```bash
mvn test
```

默认测试为纯单元测试，不需要 MySQL、Redis 或 RocketMQ。原有集成测试已禁用，只能在专用环境手动启用；测试不会写入源码目录。

### 已知限制

- 这是学习项目，不包含真实支付、退款和完整对账流程。
- Redis 是投影数据，当前没有自动重建任务；清空后部分互动数据需要重新预热。
- Spring Boot 2.3 已停止上游维护，依赖升级应在行为测试稳定后单独进行。

## 设计复盘

### 1. 缓存穿透与缓存击穿

**缓存穿透**通过缓存空值处理：查询不存在的数据时，以较短 TTL 写入空值，减少重复访问数据库。

**缓存击穿**采用逻辑过期方案：

1. 缓存 Value 中保存业务数据和逻辑过期时间，不设置物理 TTL。
2. 请求发现逻辑过期后，尝试获取互斥锁。
3. 抢到锁的线程在后台重建缓存，其他请求先返回旧数据。
4. 重建失败或线程异常时，锁依靠过期时间兜底释放。

缓存 key 不存在时，请求会回源数据库并重建逻辑过期缓存，避免应用重启或 Redis 清空后直接返回“店铺不存在”。

该方案优先保证热点接口可用性，允许短暂返回旧数据。互斥锁方案一致性更强，但会让未抢到锁的请求等待；逻辑过期方案用短暂的数据不一致换取了更稳定的读取路径。

### 2. 缓存一致性与删除补偿

当前商铺更新采用“先改数据库，事务提交后再删除缓存”的顺序：

1. 更新 MySQL 中的商铺记录。
2. 数据库事务提交后删除对应的 Redis 缓存，避免并发读把旧数据回填。
3. 如果删除缓存失败，发送 `cache-delete-topic` 消息。
4. `CacheDeleteListener` 消费消息并重试删除缓存。

这套实现没有引入进程内二级缓存，缓存一致性主要通过删除缓存和 MQ 补偿处理。对于读取多、变化少的商铺数据，该方案结构相对直接，也避免了额外维护本地缓存广播链路。

### 3. 滑动窗口限流

限流组件由三部分组成：

- `@RateLimiter` 注解：配置 Key 前缀、时间窗口、请求上限和限流维度。
- `RateLimitAspect` 切面：解析注解并组装限流 Key。
- `sliding_window.lua`：在 Redis 中原子执行窗口清理、计数和写入。

Lua 脚本使用 ZSet 保存请求时间戳，依次执行：

1. `ZREMRANGEBYSCORE` 删除窗口外记录。
2. `ZCARD` 获取当前窗口请求数。
3. 未超过上限时写入当前请求，并刷新 Key 过期时间。

选择滑动窗口而不是令牌桶，是因为秒杀和防刷场景更关注请求在时间轴上的均匀分布，而不是允许突发流量。Lua 还保证了“清理、判断、写入”不会被并发请求拆开。

### 4. Redis + Lua 高并发库存扣减

秒杀方案经历了从数据库悲观锁、数据库乐观锁到 Redis + Lua + MQ 的演进。当前实现将高并发资格判断前移到 Redis：

- `seckill:stock:<voucherId>`：保存优惠券库存。
- `seckill:order:<voucherId>`：保存已下单用户，用于一人一单校验。
- `seckill:time:<voucherId>`：保存活动开始与结束时间，由 Lua 使用 Redis 时间原子校验。
- `seckill.lua`：原子完成活动时间校验、库存检查、重复下单检查、库存扣减和用户登记。

脚本返回码含义如下：

| 返回码 | 含义 |
|---|---|
| `0` | 下单资格判断通过 |
| `1` | 库存不足 |
| `2` | 用户已下单 |
| `-1` | 秒杀库存或活动时间未初始化 |
| `3` | 当前不在活动时间窗 |

资格判断通过后，服务生成雪花订单 ID，并将订单事件写入本地事务 outbox。后台发布器可靠投递 RocketMQ，接口立即返回订单号，数据库落单由消费者异步完成。

### 5. RocketMQ 异步下单与幂等

异步链路将同步请求中的数据库操作移到消费者端：

1. `VoucherOrderServiceImpl` 执行 Lua，并通过本地事务 outbox 记录待发送订单事件。
2. `OutboxPublisher` 将事件可靠投递到 `seckill-order-topic`，发送失败会保留事件并重试。
3. `SeckillVoucherListener` 在事务内写入秒杀资格与订单、条件扣减 MySQL 库存，并创建超时事件。
4. 库存扣减必须影响恰好一行，否则事务回滚；重复订单按幂等成功处理，不再次扣库存。
5. 超时事件继续使用 RocketMQ 延迟消息触发关单。

RocketMQ 可能重复投递，因此业务侧同时依赖订单 ID 主键、`tb_seckill_qualification` 的 `(user_id, voucher_id)` 唯一约束和 outbox 事件幂等键，避免重复落单与重复扣库存。

Redis 已扣减但本地事务回滚时，会执行补偿 Lua 恢复 Redis 库存并移除用户去重标记。消息重试、对账或人工补偿仍用于处理最终一致性异常。

### 6. 未支付订单到期关闭

订单落单后发送 RocketMQ 延迟消息，当前使用延迟级别 `5`，约一分钟后检查订单状态。消费者只关闭仍处于“未支付”状态的订单。关单事务会同时恢复 MySQL 库存、删除秒杀资格，并写入 `seckill-cancel-topic` 事件；补偿消费者通过 Lua 恢复 Redis 库存、移除用户去重标记，使用户可以在取消后重新购买。

```sql
UPDATE tb_voucher_order
SET status = 4
WHERE id = ? AND status = 1;
```

其中 `1` 表示未支付，`4` 表示已取消。只有状态更新成功后才释放库存，避免重复关单和重复返还库存。与定时扫描数据库相比，延迟消息触发更直接，也不需要对全表进行周期性扫描。

### 7. 支付与关单并发

支付回调和超时关单都要求订单当前状态为“未支付”：

- 支付成功：将“未支付”更新为“已支付”。
- 超时关单：将“未支付”更新为“已取消”。

数据库行锁与状态条件保证同一时刻只有一个操作成功。真实支付渠道接入前，不暴露支付回调入口。如果关单先成功而支付回调随后到达，需要由支付渠道执行原路退款；不能直接把已关闭订单改回“已支付”，因为关单时库存已经释放，强行改状态会破坏库存约束。

### 8. 其他 Redis 应用

| 场景 | 数据结构 | 用途 |
|---|---|---|
| 博客点赞 | ZSet | 按时间戳记录点赞并生成热门博客 |
| 共同关注 | Set | 使用交集查询两个用户共同关注的用户 |
| 附近商户 | GEO | 按坐标和距离检索商铺 |
| 用户签到 | BitMap | 按位记录当月签到情况 |

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
