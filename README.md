# FreshGo 生鲜即时配送平台

FreshGo 是在“苍穹外卖 / 瑞吉外卖”教学项目基础上进行的二次开发作品。项目保留了成熟的订单与商品接口，在此基础上完成命名空间迁移、生鲜商品领域扩展、可靠性加固、管理端与 UniApp 小程序品牌改造。

> 本项目不声称从零原创。面试或代码审阅时，建议明确区分课程基线与独立完成的改造，重点展示 Git 提交、测试和设计取舍。

## 项目结构

```text
.
├── freshgo-backend/     # Spring Boot + MyBatis Maven 多模块后端
├── freshgo-admin/       # Vue 2 + TypeScript + Element UI 管理端
├── freshgo-miniapp/     # UniApp 微信小程序源码
├── docker-compose.yml   # MySQL 8 与 Redis 7 本地环境
└── .env.example         # Docker 环境变量示例
```

## 已完成的 FreshGo 改造

- Maven 坐标、模块、Java 包名和启动类迁移到 `freshgo` / `com.freshgo`。
- 数据库名和 Spring 配置前缀迁移为 `freshgo`，敏感配置改由本地文件或环境变量提供。
- 生鲜商品增加 SKU、品牌、单位、净含量、产地、储存条件、保质期和展示库存字段。
- Flyway V3 提供生鲜分类和演示商品数据；V4 将课程表原位迁移为 `product` / `product_bundle` / `staff` 等 FreshGo 表名；V5 将关联字段统一为 `product_id`、`product_bundle_id`、`product_specification`。Java 领域类已重构为 `Product` / `ProductBundle` / `Staff`，旧 URL 仅作为兼容别名保留。
- 管理端支持生鲜商品字段维护、SKU 查询、展示库存查看，并使用 FreshGo 原创 SVG 标识和绿色主题。
- 用可维护的 UniApp 源码替换小程序编译产物，完成 FreshGo 首页、文案、主题和本地联调配置。
- 下单采用 `requestId` 幂等键；订单状态更新使用“订单 ID + 原状态”条件更新；订单金额由服务端重算。
- 地址归属校验、BCrypt 渐进迁移、JWT 端隔离、事务原子性等可靠性改造均有后端测试覆盖。

## 当前边界

- `stock` 当前是展示库存，不参与下单扣减、预占或回补。
- 配送时段、库存预占、售后流程尚未实现，适合作为后续独立 Git 提交继续演进。
- 运行态数据库、Java 代码和新接口统一使用 FreshGo 领域命名；`/admin/dish`、`/admin/setmeal` 等旧 URL 只作为教学项目兼容别名保留。
- 正式微信登录失败不会再降级到共享开发用户；本地 `/loginDev` 受 `FRESHGO_DEV_LOGIN_ENABLED` 开关保护。
- CORS 默认只允许本机开发来源，部署时通过 `FRESHGO_CORS_ALLOWED_ORIGIN_PATTERNS` 明确配置管理端域名。
- 微信支付、OSS 和正式微信登录需要自行提供合规账号与凭据；仓库不包含真实密钥。

## 技术栈

- Java 8+、Spring Boot 2.7、MyBatis、PageHelper、Druid
- MySQL 8、Redis 7、Flyway、JWT、BCrypt、WebSocket
- Vue 2、TypeScript、Element UI
- UniApp、微信小程序

## 本地启动

### 1. MySQL 与 Redis

```powershell
Copy-Item .env.example .env
docker compose up -d
```

默认数据库为 `freshgo`，默认开发密码为 `freshgo_dev`。请勿在真实环境使用默认凭据。

### 2. 后端

```powershell
Copy-Item freshgo-backend/freshgo-server/src/main/resources/application-dev.example.yml `
  freshgo-backend/freshgo-server/src/main/resources/application-dev.yml

Set-Location freshgo-backend
mvn clean test
mvn spring-boot:run -pl freshgo-server
```

服务默认地址为 `http://localhost:8080`，Knife4j 文档为 `http://localhost:8080/doc.html`。首次启动时 Flyway 会依次执行 V1 至 V5。

生产或共享环境必须设置两个不同的随机 JWT 密钥：

```powershell
$env:FRESHGO_ADMIN_JWT_SECRET = "至少32字节的随机密钥"
$env:FRESHGO_USER_JWT_SECRET = "另一个至少32字节的随机密钥"
```

### 3. 管理端

旧 Vue CLI 工程推荐 Node.js 14/16：

```powershell
Set-Location freshgo-admin
npm install
npm run serve
```

Node.js 17+ 需要 OpenSSL 兼容参数，仓库已提供脚本：

```powershell
npm run serve:modern-node
npm run build:modern-node
```

### 4. 小程序

1. 使用 HBuilderX 打开 `freshgo-miniapp`。
2. 在 `freshgo-miniapp/utils/env.js` 中设置后端 HTTPS/WSS 地址。
3. 在 `manifest.json` 或本地私有配置中填写自己的微信 AppID。
4. 运行到微信开发者工具；本地调试可暂时关闭合法域名校验，发布前必须配置正式域名。

小程序会在进入确认订单页时生成一次 `requestId`。重复点击或网络重试复用同一键，成功后才生成新键。

## 数据库迁移

迁移目录：`freshgo-backend/freshgo-server/src/main/resources/db/migration/`

- `V1__baseline_schema.sql`：课程基线表结构与演示数据。
- `V2__password_and_order_idempotency.sql`：BCrypt 与订单幂等改造。
- `V3__fresh_product_catalog.sql`：生鲜商品字段、分类和演示商品。
- `V4__rename_domain_tables.sql`：无损重命名课程领域表和商品索引，最终表名为 `product_category`、`product`、`product_specification`、`staff`、`product_bundle`、`product_bundle_item`。
- `V5__rename_domain_columns.sql`：无损重命名商品、组合商品、订单明细和购物车关联字段及索引；Java/JSON 使用 `productId`、`productBundleId`、`productSpecification`、`specifications`、`items`。

已执行的迁移文件不可修改；后续库存、配送时段、售后等能力应继续新增 V6、V7 等迁移。

## 验证

```powershell
# 后端测试
Set-Location freshgo-backend
mvn test

# 管理端生产构建（Node 17+）
Set-Location ../freshgo-admin
npm run build:modern-node
```

当前后端测试覆盖下单幂等、订单状态并发、服务端金额重算、地址归属和密码迁移等场景。管理端已在 Node.js 24 环境完成生产构建。

改造验收还在两套独立 MySQL 数据库上逐一调用了全部 74 个 Controller 接口，两轮均为 74/74 通过；覆盖文件上传、Excel 导出、支付回调、用户下单和后台履约，不只验证核心链路。

## 来源说明

项目基线来自公开的“苍穹外卖 / 瑞吉外卖”教学项目，数据库 V1 和原始业务接口沿用其领域结构；FreshGo 的命名空间迁移、生鲜商品扩展、数据库 V2–V4、可靠性加固、测试、两端品牌视觉和小程序源码接入为本仓库后续改造内容。请保留本说明并遵守原项目相关许可。
