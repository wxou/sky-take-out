# FreshGo UniApp 小程序

本目录是 FreshGo 用户端的可维护 UniApp 源码，不是微信小程序编译产物。

## 本地运行

1. 使用 HBuilderX 导入当前目录。
2. 修改 `utils/env.js` 中的 `baseUrl`，本地默认指向 `http://localhost:8080/user`。
3. 无真实微信凭据时保留 `utils/env.js` 的 `useDevLogin = true`，并确保后端开发配置开启 `FRESHGO_DEV_LOGIN_ENABLED`。
4. 使用真实 AppID/Secret 联调时将 `useDevLogin` 改为 `false`。
5. 通过 HBuilderX 运行到微信开发者工具。

仓库默认使用 `touristappid`、本机地址和受开关保护的开发登录，不包含真实微信凭据。发布前必须关闭开发登录并改用已备案的 HTTPS/WSS 域名。

## FreshGo 改造

- 首页采用 FreshGo 绿色生鲜主题与代码绘制品牌视觉。
- 界面术语统一为商品、组合装、规格和生鲜门店。
- 确认订单页生成并复用 `requestId`，与后端下单幂等接口配合。
- 原远程教学环境地址已替换为本地可配置地址。

## 来源

该前端在公开的瑞吉外卖 UniApp 教学源码基础上改造。FreshGo 品牌、视觉、配置清理和下单幂等接入为后续二次开发内容。
