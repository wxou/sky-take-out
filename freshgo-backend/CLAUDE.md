# FreshGo 后端协作说明

## 项目概览

FreshGo 是 Spring Boot 2.7.3 + MyBatis 的 Maven 多模块单体后端，包名统一为 `com.freshgo`。

- `freshgo-common`：常量、异常、统一响应、JWT/OSS/微信工具、配置属性和线程上下文。
- `freshgo-pojo`：Entity、DTO、VO。
- `freshgo-server`：Controller、Service、Mapper、AOP、拦截器、WebSocket 和定时任务。

主要领域类使用 FreshGo 命名：`Staff`、`ProductCategory`、`Product`、`ProductSpecification`、`ProductBundle`、`ProductBundleItem`、`ShoppingCart`。运行态数据库表使用对应的 `staff`、`product_category`、`product`、`product_specification`、`product_bundle`、`product_bundle_item`；关联字段使用 `product_id`、`product_bundle_id`、`product_specification`，Java/JSON 对应 `productId`、`productBundleId`、`productSpecification`。旧 URL 和旧 JSON 输入别名仍兼容教学项目；新增代码不得重新引入 `com.sky`、旧 Java 类名、课程旧表名或旧领域字段。

## API 与认证

| 分组 | 新路径 | 兼容路径 | Token 请求头 |
|---|---|---|---|
| 管理端 | `/admin/staff`、`/product-category`、`/product`、`/product-bundle` | `/employee`、`/category`、`/dish`、`/setmeal` | `token` |
| 用户端 | `/user/product-category`、`/product`、`/product-bundle` | `/category`、`/dish`、`/setmeal` | `authentication` |

管理端和用户端使用不同 JWT 密钥与拦截器。不要记录完整 token。`/user/user/loginDev` 只供本地联调，并受 `freshgo.security.dev-login-enabled` 控制；生产必须关闭。

## 业务不变量

- 下单以 `(user_id, request_id)` 唯一索引兜底幂等，并回放首次结果。
- 成交金额由服务端购物车数据重新计算，不信任客户端金额。
- 订单、明细写入和购物车清理位于同一事务。
- 订单状态变更使用“订单 ID/用户 ID + 原状态”条件更新，并检查影响行数。
- 地址和用户订单操作必须同时校验当前 `user_id`。
- 历史 MD5 员工密码登录成功后渐进升级为 BCrypt。

`stock` 目前只是展示字段；库存预占/扣减、配送时段、真实微信支付退款、售后和多门店不是已实现能力。

## 常用命令

```powershell
mvn clean verify
mvn spring-boot:run -pl freshgo-server
```

本地配置从 `freshgo-server/src/main/resources/application-dev.example.yml` 复制，真实密钥不得提交。Flyway 已执行迁移不可修改；V4/V5 已完成领域表及字段重命名，后续结构变更新增 V6、V7。

## 验证要求

改动后至少执行 `mvn test`；涉及路由、鉴权、DTO 或业务流程时还要真实启动 MySQL、Redis 和后端，逐项调用受影响接口。全量验收口径为全部 74 个 Controller 方法，而不是只跑订单核心链路。
