# FreshGo 后端技术审计

## 已实现能力

FreshGo 后端已经完成 Maven 模块、Java 包名、启动类、配置前缀和主要 Java 领域类的重命名。当前源码使用 `freshgo-common`、`freshgo-pojo`、`freshgo-server` 和 `com.freshgo`，商品领域使用 `Product`、`ProductBundle`、`ProductCategory`，员工领域使用 `Staff`。

核心可靠性能力均有代码和测试依据：

- 下单通过客户端 `requestId`、应用层结果回放和 `(user_id, request_id)` 唯一索引保证幂等。
- 订单状态更新使用“主键/归属 + 原状态”条件更新并校验影响行数。
- 下单金额由服务端购物车数据使用 `BigDecimal` 重算。
- 订单主表、明细写入和购物车清理处于同一 Spring 事务。
- 地址和用户订单接口校验当前用户归属，防止横向越权。
- 管理端/用户端 JWT 使用不同密钥、请求头和拦截器；敏感员工接口使用角色切面。
- 员工密码支持历史 MD5 校验成功后自动升级 BCrypt。
- Flyway 管理 V1 基线、V2 密码和幂等、V3 生鲜商品模型、V4 FreshGo 领域表重命名、V5 领域关联字段重命名。
- 运行态领域表统一为 `product_category`、`product`、`product_specification`、`staff`、`product_bundle`、`product_bundle_item`，Mapper 不再依赖课程旧表名。
- 商品关联列统一为 `product_id`、`product_bundle_id`、`product_specification`；Java/JSON 字段统一为 `productId`、`productBundleId`、`productSpecification`、`specifications`、`items`。
- Redis/Spring Cache 用于店铺状态和商品查询，WebSocket 用于在线提醒，Spring Task 处理订单超时和门店收口。

## 验证证据

- Maven `verify`：46 个测试，0 失败、0 错误、2 个需外部环境的测试跳过。
- 管理端生产构建成功，小程序接口路径和鉴权配置完成静态检查。
- 使用两套独立 MySQL 数据库、独立 Redis 测试实例和真实启动的后端，逐一请求全部 74 个 Controller 方法，两轮结果均为 74/74。
- 全接口范围包含后台和用户端 CRUD、登录鉴权、购物车、地址、下单支付、后台履约、催单、重复下单、文件上传、报表查询、Excel 导出和支付回调。

## 本次文档审计发现并修复

- 去除 JWT 完整 token 日志。
- 正式微信登录失败不再静默降级为固定开发用户。
- `/loginDev` 增加显式配置开关，默认关闭。
- CORS 从任意来源改为可配置白名单模式，默认只允许本机开发来源。
- Swagger 标题改为 FreshGo。
- 微信登录 HTTP GET 增加连接、连接池和读取超时，外网异常不再长期挂起。
- OSS/JWT/微信配置对象的敏感字段禁止进入 `toString()`，OSS 初始化日志只保留 endpoint 和 bucket。
- 修正旧 `sky-*` 模块、`com.sky`、旧 Java 类型和“小程序只有编译产物”等过期说明。
- 通过 V4 原位重命名六张课程领域表，并修正编辑商品时误删套餐关联而未清理旧规格的 Mapper 错误。
- 通用 Controller 日志递归脱敏密码、token、密钥等字段，登录参数和响应不再泄露凭据。

## V4 数据库验证

- 已有 `freshgo` 数据库从 V3 原位升级到 V4 后正常启动，管理/用户商品查询使用新表名成功。
- 隔离空库从 V1 连续迁移到 V4，最终六张 FreshGo 领域表全部存在、六张课程旧表数量为 0。
- `product` 表索引已同步迁移为 `uk_product_sku_code` 和 `idx_product_stock`。

## V5 字段验证

- 现有数据库从 V4 升级到 V5 后，四张受影响表共 9 个 FreshGo 新列全部存在，旧列数量为 0。
- 空数据库从 V1 连续迁移到 V5，结果同样为 9 个新列、0 个旧列。
- 商品规格和组合商品关联索引已同步改名；商品、组合商品、购物车及“加购 → 下单 → 查询明细 → 取消”的新字段链路完成真实 MySQL/Redis 运行验证。
- 旧 JSON 字段只作为 `@JsonAlias` 输入兼容，不再出现在新响应中。

## 当前明确边界

以下不是漏接接口，而是尚未建设的独立业务能力：

1. `stock` 只是展示库存，没有库存流水、预占、确认扣减、超时释放和取消回补。
2. 没有可配置配送时段、容量限制和时段锁定。
3. 支付为开发模拟；真实微信支付、退款任务、回调验签和对账未形成生产闭环。
4. 没有售后单、退款审核、退货入库和售后状态机。
5. 当前是单门店、单实例；没有多门店隔离、骑手调度和可靠消息投递。
6. 没有真实业务压测数据，不能声称具体 QPS 或性能提升比例。

这些能力若继续实现，应分别建立 Flyway 增量迁移和独立 Git 提交，避免把规划方案写成现有事实。
