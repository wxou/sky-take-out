# FreshGo / Sky Take-Out

基于 Spring Boot 的外卖系统学习项目，包含商家管理端、微信小程序端和 Maven 多模块后端。当前版本在原课程项目基础上补充了参数校验、订单状态并发保护、地址数据权限、下单幂等、BCrypt 密码迁移、Flyway 数据库迁移和本地基础设施编排。

## 项目组成

```text
.
├── sky-take-out/                 # Java 后端 Maven 聚合工程
│   ├── sky-common/               # 常量、异常、工具、统一返回对象
│   ├── sky-pojo/                 # Entity、DTO、VO
│   └── sky-server/               # Controller、Service、Mapper、任务和配置
├── project-sky-admin-vue-ts/     # Vue 2 + TypeScript 商家管理端
├── mp-weixin/                    # 微信小程序编译产物（不含原始 UniApp 工程）
└── docker-compose.yml            # MySQL 8、Redis 7
```

## 技术栈

- Java 8+、Spring Boot 2.7、MyBatis、PageHelper、Druid
- MySQL 8、Redis 7、Flyway
- JWT、BCrypt、Spring Validation、WebSocket
- Vue 2、TypeScript、Element UI、微信小程序

## 本地快速启动

### 1. 准备环境

- JDK 8 或更高版本
- Maven 3.8+
- Docker Desktop / Docker Engine（用于 MySQL 和 Redis）
- Node.js 14/16（仅管理端前端需要；旧版 Vue CLI 不建议直接使用最新 Node）

### 2. 启动 MySQL 和 Redis

PowerShell：

```powershell
Copy-Item .env.example .env
docker compose up -d
docker compose ps
```

默认连接信息：

| 服务 | 地址 | 默认值 |
|---|---|---|
| MySQL | `localhost:3306` | 数据库 `sky_take_out`，用户 `root`，密码 `sky_take_out_dev` |
| Redis | `localhost:6379` | 无密码，数据库编号 `10` |

如端口或密码冲突，请修改根目录 `.env`。该文件只供 Docker Compose 读取，不会提交到 Git；Spring Boot 不会自动加载它，因此还需要把相同的 `DB_*`、`REDIS_*` 值同步到环境变量或后端本地配置。

### 3. 创建后端本地配置

```powershell
Copy-Item sky-take-out/sky-server/src/main/resources/application-dev.example.yml `
  sky-take-out/sky-server/src/main/resources/application-dev.yml
```

示例配置支持通过环境变量覆盖数据库、Redis、微信和 OSS 参数。真实密钥只能放在本地配置、环境变量或密钥管理系统中，不要提交到仓库。

生产或共享环境必须显式设置两个独立且随机的 JWT 密钥：

```powershell
$env:SKY_ADMIN_JWT_SECRET = "替换为至少32字节的随机密钥"
$env:SKY_USER_JWT_SECRET = "替换为另一个至少32字节的随机密钥"
```

### 4. 启动后端

```powershell
Set-Location sky-take-out
mvn clean package
java -jar sky-server/target/sky-server-1.0-SNAPSHOT.jar
```

服务默认地址：`http://localhost:8080`，接口文档：`http://localhost:8080/doc.html`。

首次创建空数据库时，Flyway 会自动创建 11 张业务表和演示数据。默认管理账号：

- 用户名：`admin`
- 密码：`123456`

密码在数据库中以 BCrypt 保存。首次登录后请立即修改默认密码。

### 5. 启动管理端

```powershell
Set-Location project-sky-admin-vue-ts
npm install
npm run serve
```

开发环境后端地址位于 `.env.development`。生产构建使用 `npm run build`。

### 6. 微信小程序

用微信开发者工具打开 `mp-weixin`。该目录是编译结果，不包含原始 UniApp/Vue 源码；仓库中对下单 `requestId` 的兼容修改位于编译后的 `common/vendor.js`，以后若重新获得并编译原始小程序工程，需要在源码中重新实现同样逻辑。

## 数据库迁移

迁移脚本位于：

```text
sky-take-out/sky-server/src/main/resources/db/migration/
├── V1__baseline_schema.sql
└── V2__password_and_order_idempotency.sql
```

- **空数据库**：依次执行 V1、V2，完成建表、演示数据和幂等字段创建。
- **已有非空数据库且没有 Flyway 历史表**：`baseline-on-migrate` 会把现状标记为 V1，然后只执行 V2；不会执行 V1 中的建表和演示数据，也不会删除现有数据。
- 已纳入 Flyway 后，不要修改已经执行过的迁移文件。后续结构变化应新增 `V3__...sql`、`V4__...sql`。
- 首次在重要数据库启用前必须先备份，并用测试库演练迁移。

## 下单幂等

`POST /user/order/submit` 请求体新增必填字段：

```json
{
  "requestId": "8cabde41-8353-4ac8-a6d2-5a7ccf132ced",
  "addressBookId": 1,
  "payMethod": 1,
  "remark": "少辣",
  "deliveryStatus": 1,
  "tablewareStatus": 1,
  "amount": 0.01
}
```

规则：

1. 客户端在用户开始一次下单操作时生成 UUID，最大 64 个字符。
2. 网络超时、重复点击或重试时必须复用同一个 `requestId`。
3. 首次成功返回后，下一次新订单必须生成新的 `requestId`。
4. 数据库唯一索引 `(user_id, request_id)` 是最终并发防线；重复请求返回首次创建的订单，不会再次写订单明细或清空购物车。
5. 同一个 `requestId` 不得用于不同的订单内容，否则服务端仍返回第一次创建的订单。

## 密码兼容迁移

- 新增员工和主动修改密码统一使用 BCrypt。
- 历史员工表中合法的 32 位 MD5 密码仍可登录。
- 旧密码验证成功后，服务端会立即把该账号密码升级为 BCrypt；迁移不要求停机或一次性重置所有账号。
- 不识别明文密码或其他未知散列格式。

## 数据权限

用户地址的查询、更新、删除和设置默认地址均在 SQL 层同时限定 `id` 与当前 `user_id`。业务层还会覆盖客户端传入的用户 ID 并检查影响行数，避免通过猜测地址 ID 访问其他用户的数据。

## 测试

后端测试：

```powershell
Set-Location sky-take-out
mvn clean test
```

管理端测试：

```powershell
Set-Location project-sky-admin-vue-ts
npm run lint
npm run test:unit
```

重点回归范围包括地址归属、订单状态并发、下单幂等、服务端金额计算、旧 MD5 升级和 BCrypt 登录。

## 常用运维命令

```powershell
# 查看基础设施状态
docker compose ps

# 查看日志
docker compose logs -f mysql
docker compose logs -f redis

# 停止容器但保留数据卷
docker compose down

# 重新启动
docker compose up -d
```

不要在包含重要数据的环境执行 `docker compose down -v`，该命令会删除 MySQL 和 Redis 数据卷。

## 配置与安全注意事项

- `application-dev.yml`、`.env`、证书和私钥均已被忽略。
- 示例中的默认密码和 JWT 开发密钥只能用于本机开发。
- 正式环境应使用 HTTPS/WSS、限制 CORS 来源，并关闭开发登录和模拟支付能力。
- 不要在日志中输出密码、完整 JWT、微信回调明文或云服务密钥。

## 数据库基线来源

V1 表结构参考了公开的苍穹外卖课程 `sky.sql`，并按当前实体和 Mapper 做了核对，同时升级为 `utf8mb4`、补充查询索引、使用 BCrypt 管理员密码以及少量可离线使用的演示数据：

- <https://github.com/shuhongfan/sky-take-out/tree/main/%E8%B5%84%E6%96%99/day01/%E6%95%B0%E6%8D%AE%E5%BA%93>
